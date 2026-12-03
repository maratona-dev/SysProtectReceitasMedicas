export type SituacaoAnalise =
  | 'NORMAL'
  | 'SUSPEITA'
  | 'FRAUDE_A_CONFIRMAR'
  | 'FRAUDE_CONFIRMADA'
  | 'FALSO_POSITIVO';

export const SITUACAO_ANALISE_LABELS: Record<SituacaoAnalise, string> = {
  NORMAL: 'Normal',
  SUSPEITA: 'Suspeita',
  FRAUDE_A_CONFIRMAR: 'Fraude a Confirmar',
  FRAUDE_CONFIRMADA: 'Fraude Confirmada',
  FALSO_POSITIVO: 'Falso Positivo',
};

export interface PacienteResponse {
  id: string;
  nome: string;
  cpf: string;
  dataNascimento: string;
  ativo: boolean;
}

export interface MedicoResponse {
  id: string;
  nome: string;
  crm: string;
  ufCrm: string;
  especialidade: string;
  crmAtivo: boolean;
}

export interface ReceitaItemResponse {
  id: string;
  medicamentoId: string;
  medicamentoNome: string;
  dosagemPrescrita: string;
  quantidade: number;
  posologia: string;
}

export interface FraudeResponse {
  id: string;
  receitaId: string;
  tipoFraude: string;
  descricaoTipoFraude: string;
  severidade: number;
  dataDeteccao: string;
  detalhesEvidencia: string;
  resolvida: boolean;
}

export interface ReceitaResponse {
  id: string;
  codigoReceita: string;
  hashConteudo: string;
  dataEmissao: string;
  dataValidade: string;
  assinaturaValida: boolean;
  validadeOk: boolean;
  situacaoAnalise: SituacaoAnalise;
  descricaoSituacao: string;
  paciente: PacienteResponse;
  medico: MedicoResponse;
  itens: ReceitaItemResponse[];
  fraudes: FraudeResponse[];
}

export interface ReceitaItemRequest {
  medicamentoId: string;
  dosagemPrescrita: string;
  quantidade: number;
  posologia?: string;
}

export interface ReceitaRequest {
  codigoReceita: string;
  hashConteudo: string;
  dataEmissao: string;
  dataValidade: string;
  assinaturaDigital?: string;
  pacienteId: string;
  medicoId: string;
  unidadeGestoraId: string;
  itens: ReceitaItemRequest[];
}

export interface ReceitaProcessamentoResponse {
  receitaId: string;
  codigoReceita: string;
  status: string;
}

export interface AtualizarSituacaoReceitaRequest {
  situacaoAnalise: SituacaoAnalise;
}

export interface ReceitaFilters {
  codigoReceita?: string;
  situacaoAnalise?: SituacaoAnalise;
  pacienteId?: string;
  medicoId?: string;
  unidadeGestoraId?: string;
}
