import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { EnumCatalogService } from './enum-catalog.service';

describe('EnumCatalogService', () => {
  let service: EnumCatalogService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [EnumCatalogService],
    });
    service = TestBed.inject(EnumCatalogService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('loads stable enum codes with localized descriptions', () => {
    service.listar().subscribe((catalog) => {
      expect(catalog.categoriasFraude[0].codigo).toBe('MEDICO_INVALIDO');
      expect(catalog.categoriasFraude[0].descricao).toBe('Médico Inválido');
    });
    const request = httpMock.expectOne(`${environment.apiUrl}${environment.apiPrefix}/enums`);
    expect(request.request.method).toBe('GET');
    request.flush({
      situacoesAnalise: [],
      categoriasFraude: [{ codigo: 'MEDICO_INVALIDO', descricao: 'Médico Inválido', valor: 1 }],
      statusProcessamentoReceita: [],
      tiposReceita: [],
    });
  });
});
