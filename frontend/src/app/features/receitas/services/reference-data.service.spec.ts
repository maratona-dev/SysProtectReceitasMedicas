import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { environment } from '../../../../environments/environment';
import { ReferenceDataService } from './reference-data.service';

describe('ReferenceDataService', () => {
  let service: ReferenceDataService;
  let httpMock: HttpTestingController;
  const base = `${environment.apiUrl}${environment.apiPrefix}`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [ReferenceDataService],
    });
    service = TestBed.inject(ReferenceDataService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('loads minimal patient choices for the OCR review form', () => {
    service.pacientes().subscribe((page) => {
      expect(page.content[0]).toEqual({ id: 'patient-1', label: 'Paciente', detail: null });
    });
    const request = httpMock.expectOne((req) =>
      req.url === `${base}/pacientes/lookup`
      && req.params.get('size') === '100');
    expect(request.request.method).toBe('GET');
    request.flush({
      content: [{ id: 'patient-1', label: 'Paciente', detail: null }],
    });
  });

  it('requests only the authenticated user assigned units', () => {
    service.unidadesDoUsuario().subscribe();
    const request = httpMock.expectOne(`${base}/unidades-gestoras/mine`);
    expect(request.request.method).toBe('GET');
    request.flush([]);
  });

  it('loads active units for administrative recipe creation', () => {
    service.unidadesAtivas().subscribe((units) => {
      expect(units).toEqual([{ id: 'unit-1', label: 'Unidade', detail: 'UG-1' }]);
    });
    const request = httpMock.expectOne((req) =>
      req.url === `${base}/unidades-gestoras`
      && req.params.get('page') === '0'
      && req.params.get('size') === '100'
      && req.params.get('ativo') === 'true');
    expect(request.request.method).toBe('GET');
    request.flush({ content: [{ id: 'unit-1', nome: 'Unidade', codigo: 'UG-1' }] });
  });
});
