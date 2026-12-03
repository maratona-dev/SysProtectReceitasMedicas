import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { QueryParams } from '../../../core/models/query-params.model';
import {
  FraudeResponse,
  FraudeFilters,
  AtualizarResolucaoFraudeRequest,
} from '../models/fraude.models';

const BASE = `${environment.apiUrl}${environment.apiPrefix}/fraudes`;

@Injectable({ providedIn: 'root' })
export class FraudeService {
  constructor(private readonly http: HttpClient) {}

  listar(
    pageable: QueryParams,
    filters?: FraudeFilters
  ): Observable<Page<FraudeResponse>> {
    let params = new HttpParams()
      .set('page', String(pageable.page ?? 0))
      .set('size', String(pageable.size ?? 20));

    if (pageable.sort) {
      params = params.set('sort', pageable.sort);
    }

    if (filters?.receitaId) {
      params = params.set('receitaId', filters.receitaId);
    }
    if (filters?.tipoFraude) {
      params = params.set('tipoFraude', filters.tipoFraude);
    }
    if (filters?.resolvida !== undefined) {
      params = params.set('resolvida', String(filters.resolvida));
    }

    return this.http.get<Page<FraudeResponse>>(BASE, { params });
  }

  buscarPorId(id: string): Observable<FraudeResponse> {
    return this.http.get<FraudeResponse>(`${BASE}/${id}`);
  }

  listarPorReceita(receitaId: string): Observable<FraudeResponse[]> {
    return this.http.get<FraudeResponse[]>(`${BASE}/receita/${receitaId}`);
  }

  atualizarResolucao(id: string, resolvida: boolean): Observable<FraudeResponse> {
    return this.http.patch<FraudeResponse>(
      `${BASE}/${id}/resolucao`,
      null,
      { params: new HttpParams().set('resolvida', String(resolvida)) }
    );
  }
}
