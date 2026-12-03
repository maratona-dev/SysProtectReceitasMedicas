import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';

export interface LookupOption {
  id: string;
  label: string;
  detail: string | null;
}

@Injectable({ providedIn: 'root' })
export class ReferenceDataService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}${environment.apiPrefix}`;

  pacientes(): Observable<Page<LookupOption>> {
    return this.lookupPage('pacientes');
  }

  medicos(): Observable<Page<LookupOption>> {
    return this.lookupPage('medicos');
  }

  medicamentos(): Observable<Page<LookupOption>> {
    return this.lookupPage('medicamentos');
  }

  unidadesDoUsuario(): Observable<LookupOption[]> {
    return this.http.get<LookupOption[]>(`${this.base}/unidades-gestoras/mine`);
  }

  private lookupPage(resource: string): Observable<Page<LookupOption>> {
    const params = new HttpParams().set('page', '0').set('size', '100');
    return this.http.get<Page<LookupOption>>(`${this.base}/${resource}/lookup`, { params });
  }
}
