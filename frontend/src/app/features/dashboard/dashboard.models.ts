export interface DashboardStats {
  totalAnalisadas: number;
  aprovadas: number;
  necessitamAtencao: number;
  suspeitas: number;
}

export interface AnaliseRecente {
  id: string;
  receita: string;
  paciente: string;
  medico: string;
  tipoReceita: string;
  situacao: 'APROVADA' | 'ATENCAO' | 'SUSPEITA' | 'FRAUDE_CONFIRMADA';
  data: string;
}

export interface DistribuicaoItem {
  label: string;
  valor: number;
  cor: string;
}

export type StatusVariant = 'default' | 'success' | 'warning' | 'danger' | 'info';
