import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../environments/environment';
import { UnitContextService } from './unit-context.service';

describe('UnitContextService', () => {
  let service: UnitContextService;
  let httpMock: HttpTestingController;

  const endpoint = `${environment.apiUrl}${environment.apiPrefix}/unidades-gestoras/mine`;
  const units = [
    { id: 'unit-1', label: 'Unidade Norte', detail: 'NORTE' },
    { id: 'unit-2', label: 'Unidade Sul', detail: 'SUL' },
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [HttpClientTestingModule] });
    service = TestBed.inject(UnitContextService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('loads the authorized units and selects the first one by default', () => {
    service.load();

    const request = httpMock.expectOne(endpoint);
    expect(request.request.method).toBe('GET');
    request.flush(units);

    expect(service.units()).toEqual(units);
    expect(service.selectedUnitId()).toBe('unit-1');
  });

  it('does not allow selecting a unit outside the authorized list', () => {
    service.load();
    httpMock.expectOne(endpoint).flush(units);

    service.select('unit-2');
    expect(service.selectedUnitId()).toBe('unit-2');

    service.select('unassigned-unit');
    expect(service.selectedUnitId()).toBe('unit-2');
  });
});
