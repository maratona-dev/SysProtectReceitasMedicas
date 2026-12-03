import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';

export type CatalogKey =
  | 'pacientes'
  | 'medicos'
  | 'medicamentos'
  | 'unidades-gestoras'
  | 'tipos-fraude'
  | 'taloes-ativos'
  | 'taloes-suspensos'
  | 'condicoes-teste'
  | 'cenarios-teste';

export interface CatalogRow {
  id: string;
  [key: string]: unknown;
}

export type CatalogPayloadValue = string | number | boolean | null;
export type CatalogPayload = Record<string, CatalogPayloadValue>;

@Injectable({ providedIn: 'root' })
export class CatalogAdminService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}${environment.apiPrefix}`;

  listar(resource: CatalogKey, page = 0, size = 100): Observable<Page<CatalogRow>> {
    const params = new HttpParams()
      .set('page', String(page))
      .set('size', String(size));
    return this.http.get<Page<CatalogRow>>(`${this.base}/${resource}`, { params });
  }

  criar(resource: CatalogKey, payload: CatalogPayload): Observable<CatalogRow> {
    return this.http.post<CatalogRow>(`${this.base}/${resource}`, payload);
  }

  atualizar(resource: CatalogKey, id: string, payload: CatalogPayload): Observable<CatalogRow> {
    return this.http.put<CatalogRow>(`${this.base}/${resource}/${id}`, payload);
  }
}
