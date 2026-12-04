import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

const API = `${environment.apiUrl}${environment.apiPrefix}`;

export type StatusIaProcessamento = 'PENDENTE' | 'PROCESSANDO' | 'CONCLUIDO' | 'ERRO';

export interface IaFraudeEvidencia {
  codigo: string;
  descricao: string;
  severidade: number;
  evidencia: string;
}

export interface IaResultado {
  status: string;
  fraude: boolean;
  confianca: number;
  fraudes: IaFraudeEvidencia[];
  mensagem: string;
}

export interface IaProcessamentoStatus {
  sguid: string;
  receitaId: string;
  status: StatusIaProcessamento;
  resultado: IaResultado | null;
  erro: string | null;
  tentativas: number;
  criadoEm: string;
  atualizadoEm: string;
}

export interface ReceitaImagemStatus {
  receitaId: string;
  status: string;
  textoOcr: string | null;
  resultadoGemini: string | null;
  tentativas: number;
  erro: string | null;
  atualizadoEm: string;
}

@Injectable({ providedIn: 'root' })
export class AnalysisService {
  private readonly http = inject(HttpClient);

  consultarIaPorReceita(receitaId: string): Observable<IaProcessamentoStatus> {
    return this.http.get<IaProcessamentoStatus>(`${API}/ia/receitas/${receitaId}`);
  }

  consultarImagem(receitaId: string): Observable<ReceitaImagemStatus> {
    return this.http.get<ReceitaImagemStatus>(`${API}/receitas/${receitaId}/processamento`);
  }
}
