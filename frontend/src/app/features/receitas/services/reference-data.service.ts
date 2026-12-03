import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { map, Observable } from 'rxjs';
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

  unidadesAtivas(): Observable<LookupOption[]> {
    const params = new HttpParams()
      .set('page', '0')
      .set('size', '100')
      .set('ativo', 'true');
    return this.http
      .get<Page<{ id: string; codigo: string; nome: string }>>(
        `${this.base}/unidades-gestoras`,
        { params },
      )
      .pipe(map((page) => page.content.map((unit) => ({
        id: unit.id,
        label: unit.nome,
        detail: unit.codigo,
      }))));
  }

  private lookupPage(resource: string): Observable<Page<LookupOption>> {
    const params = new HttpParams().set('page', '0').set('size', '100');
    return this.http.get<Page<LookupOption>>(`${this.base}/${resource}/lookup`, { params });
  }
}
