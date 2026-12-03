import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { FraudeService } from './fraude.service';
import { environment } from '../../../../environments/environment';

describe('FraudeService', () => {
  let service: FraudeService;
  let httpMock: HttpTestingController;

  const baseUrl = `${environment.apiUrl}${environment.apiPrefix}/fraudes`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [FraudeService],
    });
    service = TestBed.inject(FraudeService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should list fraudes with filters', () => {
    const mockPage = {
      content: [
        {
          id: 'f1',
          receitaId: 'r1',
          tipoFraude: 'RECEITA_DUPLICADA',
          descricaoTipoFraude: 'Receita Duplicada',
          severidade: 4,
          dataDeteccao: '2024-01-01T10:00:00',
          detalhesEvidencia: 'evidência',
          resolvida: false,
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

    service.listar({ page: 0, size: 20 }, { tipoFraude: 'RECEITA_DUPLICADA' }).subscribe();

    const req = httpMock.expectOne((request) => {
      return (
        request.url === baseUrl &&
        request.params.get('tipoFraude') === 'RECEITA_DUPLICADA'
      );
    });
    expect(req.request.method).toBe('GET');
    req.flush(mockPage);
  });

  it('should get fraude by id', () => {
    const mockFraude = {
      id: 'f1',
      receitaId: 'r1',
      tipoFraude: 'RECEITA_DUPLICADA',
      descricaoTipoFraude: 'Receita Duplicada',
      severidade: 4,
      dataDeteccao: '2024-01-01T10:00:00',
      detalhesEvidencia: 'evidência',
      resolvida: false,
    };

    service.buscarPorId('f1').subscribe();
    const req = httpMock.expectOne(`${baseUrl}/f1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockFraude);
  });

  it('should list fraudes by receita', () => {
    const mockFraudes = [
      { id: 'f1', receitaId: 'r1', tipoFraude: 'RECEITA_VENCIDA', descricaoTipoFraude: 'Receita Vencida', severidade: 3, dataDeteccao: '2024-01-01T10:00:00', detalhesEvidencia: 'x', resolvida: false },
    ];

    service.listarPorReceita('r1').subscribe();
    const req = httpMock.expectOne(`${baseUrl}/receita/r1`);
    expect(req.request.method).toBe('GET');
    req.flush(mockFraudes);
  });

  it('should update resolucao', () => {
    const mockUpdated = {
      id: 'f1',
      resolvida: true,
    } as any;

    service.atualizarResolucao('f1', true).subscribe();
    const req = httpMock.expectOne((request) => {
      return request.url === `${baseUrl}/f1/resolucao` && request.params.get('resolvida') === 'true';
    });
    expect(req.request.method).toBe('PATCH');
    req.flush(mockUpdated);
  });
});
