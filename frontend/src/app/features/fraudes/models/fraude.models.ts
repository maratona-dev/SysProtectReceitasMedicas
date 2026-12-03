export type CategoriaFraude =
  | 'MEDICO_INVALIDO'
  | 'CRM_INEXISTENTE'
  | 'RECEITA_ADULTERADA'
  | 'RECEITA_DUPLICADA'
  | 'PACIENTE_INEXISTENTE'
  | 'MEDICAMENTO_INVALIDO'
  | 'DOSAGEM_INVALIDA'
  | 'RECEITA_VENCIDA'
  | 'ASSINATURA_INVALIDA'
  | 'RECEITA_FALSA'
  | 'TALAO_SUSPENSO';

export const CATEGORIA_FRAUDE_LABELS: Record<CategoriaFraude, string> = {
  MEDICO_INVALIDO: 'Médico Inválido',
  CRM_INEXISTENTE: 'CRM Inexistente',
  RECEITA_ADULTERADA: 'Receita Adulterada',
  RECEITA_DUPLICADA: 'Receita Duplicada',
  PACIENTE_INEXISTENTE: 'Paciente Inexistente',
  MEDICAMENTO_INVALIDO: 'Medicamento Inválido',
  DOSAGEM_INVALIDA: 'Dosagem Inválida',
  RECEITA_VENCIDA: 'Receita Vencida',
  ASSINATURA_INVALIDA: 'Assinatura Inválida',
  RECEITA_FALSA: 'Receita Falsa',
  TALAO_SUSPENSO: 'Talão Suspenso',
};

export interface FraudeResponse {
  id: string;
  receitaId: string;
  tipoFraude: CategoriaFraude;
  descricaoTipoFraude: string;
  severidade: number;
  dataDeteccao: string;
  detalhesEvidencia: string;
  resolvida: boolean;
}

export interface FraudeFilters {
  receitaId?: string;
  tipoFraude?: CategoriaFraude;
  resolvida?: boolean;
}

export interface AtualizarResolucaoFraudeRequest {
  resolvida: boolean;
}
