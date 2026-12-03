import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { QueryParams } from '../../../core/models/query-params.model';
import {
  ReceitaResponse,
  ReceitaRequest,
  ReceitaFilters,
  AtualizarSituacaoReceitaRequest,
  ReceitaProcessamentoResponse,
} from '../models/receita.models';

const BASE = `${environment.apiUrl}${environment.apiPrefix}/receitas`;

@Injectable({ providedIn: 'root' })
export class ReceitaService {
  constructor(private readonly http: HttpClient) {}

  listar(
    pageable: QueryParams,
    filters?: ReceitaFilters
  ): Observable<Page<ReceitaResponse>> {
    let params = new HttpParams()
      .set('page', String(pageable.page ?? 0))
      .set('size', String(pageable.size ?? 20));

    if (pageable.sort) {
      params = params.set('sort', pageable.sort);
    }

    if (filters?.codigoReceita) {
      params = params.set('codigoReceita', filters.codigoReceita);
    }
    if (filters?.situacaoAnalise) {
      params = params.set('situacaoAnalise', filters.situacaoAnalise);
    }
    if (filters?.pacienteId) {
      params = params.set('pacienteId', filters.pacienteId);
    }
    if (filters?.medicoId) {
      params = params.set('medicoId', filters.medicoId);
    }
    if (filters?.unidadeGestoraId) {
      params = params.set('unidadeGestoraId', filters.unidadeGestoraId);
    }

    return this.http.get<Page<ReceitaResponse>>(BASE, { params });
  }

  buscarPorId(id: string): Observable<ReceitaResponse> {
    return this.http.get<ReceitaResponse>(`${BASE}/${id}`);
  }

  criar(request: ReceitaRequest): Observable<ReceitaResponse> {
    return this.http.post<ReceitaResponse>(BASE, request);
  }

  criarComImagem(
    request: ReceitaRequest,
    image: File
  ): Observable<ReceitaProcessamentoResponse> {
    const form = new FormData();
    form.append(
      'dados',
      new Blob([JSON.stringify(request)], { type: 'application/json' })
    );
    form.append('imagem', image, image.name);
    return this.http.post<ReceitaProcessamentoResponse>(`${BASE}/com-imagem`, form);
  }

  atualizarSituacao(
    id: string,
    request: AtualizarSituacaoReceitaRequest
  ): Observable<ReceitaResponse> {
    return this.http.patch<ReceitaResponse>(`${BASE}/${id}/situacao`, request);
  }
}
