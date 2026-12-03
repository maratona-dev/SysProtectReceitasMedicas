import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { CatalogAdminService } from './catalog-admin.service';

describe('CatalogAdminService', () => {
  let service: CatalogAdminService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiUrl}${environment.apiPrefix}`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CatalogAdminService],
    });
    service = TestBed.inject(CatalogAdminService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('lists catalog records with pagination', () => {
    service.listar('pacientes').subscribe();
    const request = httpMock.expectOne((req) =>
      req.url === `${base}/pacientes`
      && req.params.get('page') === '0'
      && req.params.get('size') === '100');
    expect(request.request.method).toBe('GET');
    request.flush({ content: [] });
  });

  it('creates and updates records through the matching endpoints', () => {
    const payload = { nome: 'Paciente de teste', ativo: true };
    service.criar('pacientes', payload).subscribe();
    const create = httpMock.expectOne(`${base}/pacientes`);
    expect(create.request.method).toBe('POST');
    expect(create.request.body).toEqual(payload);
    create.flush({ id: 'patient-1' });

    service.atualizar('pacientes', 'patient-1', payload).subscribe();
    const update = httpMock.expectOne(`${base}/pacientes/patient-1`);
    expect(update.request.method).toBe('PUT');
    expect(update.request.body).toEqual(payload);
    update.flush({ id: 'patient-1' });
  });
});
