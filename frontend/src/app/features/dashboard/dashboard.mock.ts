import { DashboardStats, AnaliseRecente, DistribuicaoItem } from './dashboard.models';

/**
 * Dados mockados — EXCLUSIVAMENTE para demonstração da interface.
 * NÃO representam informações reais do banco de dados.
 */
export const MOCK_DASHBOARD_STATS: DashboardStats = {
  totalAnalisadas: 1247,
  aprovadas: 891,
  necessitamAtencao: 156,
  suspeitas: 200,
};

export const MOCK_ANALISES_RECENTES: AnaliseRecente[] = [
  {
    id: 'ANA-001247',
    receita: 'REC-2026-01247',
    paciente: 'Maria Silva Santos',
    medico: 'Dr. Carlos Almeida - CRM 12345',
    tipoReceita: 'Receita Branca',
    situacao: 'APROVADA',
    data: '02/12/2026 08:15',
  },
  {
    id: 'ANA-001246',
    receita: 'REC-2026-01246',
    paciente: 'José Oliveira Pereira',
    medico: 'Dra. Ana Beatriz Costa - CRM 23456',
    tipoReceita: 'Receita Amarela',
    situacao: 'ATENCAO',
    data: '01/12/2026 14:30',
  },
  {
    id: 'ANA-001245',
    receita: 'REC-2026-01245',
    paciente: 'Fernanda Lima Rocha',
    medico: 'Dr. Ricardo Souza - CRM 34567',
    tipoReceita: 'Receita Azul',
    situacao: 'SUSPEITA',
    data: '01/12/2026 09:45',
  },
  {
    id: 'ANA-001244',
    receita: 'REC-2026-01244',
    paciente: 'Paulo Roberto Mendes',
    medico: 'Dra. Juliana Ferreira - CRM 45678',
    tipoReceita: 'Receita Branca',
    situacao: 'APROVADA',
    data: '30/11/2026 16:20',
  },
  {
    id: 'ANA-001243',
    receita: 'REC-2026-01243',
    paciente: 'Lucas Almeida Dias',
    medico: 'Dr. Marcos Vinícius - CRM 56789',
    tipoReceita: 'Receita Amarela',
    situacao: 'ATENCAO',
    data: '30/11/2026 11:05',
  },
];

export const MOCK_DISTRIBUICAO: DistribuicaoItem[] = [
  { label: 'Aprovadas', valor: 891, cor: '#15803d' },
  { label: 'Necessitam Atenção', valor: 156, cor: '#b45309' },
  { label: 'Suspeitas', valor: 200, cor: '#b91c1c' },
];
