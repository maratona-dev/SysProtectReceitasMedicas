import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { ReceitaService } from './receita.service';
import { environment } from '../../../../environments/environment';

describe('ReceitaService', () => {
  let service: ReceitaService;
  let httpMock: HttpTestingController;

  const baseUrl = `${environment.apiUrl}${environment.apiPrefix}/receitas`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ReceitaService],
    });
    service = TestBed.inject(ReceitaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should list receitas with pagination and filters', () => {
    const mockPage = {
      content: [
        {
          id: '11111111-1111-1111-1111-111111111111',
          codigoReceita: 'REC-001',
          hashConteudo: 'hash',
          dataEmissao: '2024-01-01T10:00:00',
          dataValidade: '2024-12-31',
          assinaturaValida: true,
          validadeOk: true,
          situacaoAnalise: 'NORMAL',
          descricaoSituacao: 'Normal',
          paciente: { id: 'p1', nome: 'Paciente A', cpf: '12345678901', dataNascimento: '1980-01-01', ativo: true },
          medico: { id: 'm1', nome: 'Medico A', crm: '12345', ufCrm: 'SP', especialidade: 'Cardio', crmAtivo: true },
          itens: [],
          fraudes: [],
        },
      ],
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 20,
      numberOfElements: 1,
      empty: false,
      first: true,
      last: true,
      pageable: { pageNumber: 0, pageSize: 20, sort: { empty: false, sorted: true, unsorted: false }, offset: 0, paged: true, unpaged: false },
    };

    service.listar({ page: 0, size: 20, sort: 'dataEmissao,desc' }, { codigoReceita: 'REC' }).subscribe();

    const req = httpMock.expectOne((request) => {
      return (
        request.url === baseUrl &&
        request.params.get('page') === '0' &&
        request.params.get('size') === '20' &&
        request.params.get('sort') === 'dataEmissao,desc' &&
        request.params.get('codigoReceita') === 'REC'
      );
    });
    expect(req.request.method).toBe('GET');
    req.flush(mockPage);
  });

  it('should get receita by id', () => {
    const mockReceita = {
      id: '11111111-1111-1111-1111-111111111111',
      codigoReceita: 'REC-001',
      hashConteudo: 'hash',
      dataEmissao: '2024-01-01T10:00:00',
      dataValidade: '2024-12-31',
      assinaturaValida: true,
      validadeOk: true,
      situacaoAnalise: 'NORMAL',
      descricaoSituacao: 'Normal',
      paciente: { id: 'p1', nome: 'Paciente A', cpf: '12345678901', dataNascimento: '1980-01-01', ativo: true },
      medico: { id: 'm1', nome: 'Medico A', crm: '12345', ufCrm: 'SP', especialidade: 'Cardio', crmAtivo: true },
      itens: [],
      fraudes: [],
    };

    service.buscarPorId('11111111-1111-1111-1111-111111111111').subscribe();
    const req = httpMock.expectOne(`${baseUrl}/11111111-1111-1111-1111-111111111111`);
    expect(req.request.method).toBe('GET');
    req.flush(mockReceita);
  });

  it('should create a receita', () => {
    const mockCreated = {
      id: '22222222-2222-2222-2222-222222222222',
      codigoReceita: 'REC-002',
    } as any;

    const request = {
      codigoReceita: 'REC-002',
      hashConteudo: 'hash',
      dataEmissao: '2024-01-01T10:00:00',
      dataValidade: '2024-12-31',
      pacienteId: 'p1',
      medicoId: 'm1',
      unidadeGestoraId: 'u1',
      itens: [
        {
          medicamentoId: 'med1',
          dosagemPrescrita: '500',
          quantidade: 1,
          posologia: '1x ao dia',
        },
      ],
    };

    service.criar(request).subscribe();
    const req = httpMock.expectOne(baseUrl);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(mockCreated);
  });

  it('should submit the recipe fields and image for asynchronous processing', () => {
    const image = new File(['image'], 'recipe.png', { type: 'image/png' });
    const request = {
      codigoReceita: 'REC-003',
      hashConteudo: 'hash',
      dataEmissao: '2024-01-01T10:00:00',
      dataValidade: '2024-12-31',
      pacienteId: '11111111-1111-4111-8111-111111111111',
      medicoId: '22222222-2222-4222-8222-222222222222',
      unidadeGestoraId: '33333333-3333-4333-8333-333333333333',
      itens: [{
        medicamentoId: '44444444-4444-4444-8444-444444444444',
        dosagemPrescrita: '500 mg',
        quantidade: 1,
      }],
    };

    service.criarComImagem(request, image).subscribe();
    const req = httpMock.expectOne(`${baseUrl}/com-imagem`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toBeInstanceOf(FormData);
    const body = req.request.body as FormData;
    expect(body.get('dados')).toBeInstanceOf(Blob);
    expect(body.get('imagem')).toBeTruthy();
    req.flush({
      receitaId: '55555555-5555-4555-8555-555555555555',
      codigoReceita: 'REC-003',
      status: 'PENDENTE',
    });
  });

  it('should update situacao', () => {
    const mockUpdated = {
      id: '11111111-1111-1111-1111-111111111111',
      situacaoAnalise: 'SUSPEITA',
    } as any;

    service.atualizarSituacao('11111111-1111-1111-1111-111111111111', {
      situacaoAnalise: 'SUSPEITA',
    }).subscribe();
    const req = httpMock.expectOne(
      `${baseUrl}/11111111-1111-1111-1111-111111111111/situacao`
    );
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ situacaoAnalise: 'SUSPEITA' });
    req.flush(mockUpdated);
  });

});
