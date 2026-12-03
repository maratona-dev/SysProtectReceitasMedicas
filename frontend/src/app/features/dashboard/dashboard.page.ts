import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BadgeComponent } from '../../shared/components/badge/badge.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ButtonComponent } from '../../shared/components/button/button.component';
import {
  DashboardStats,
  AnaliseRecente,
  DistribuicaoItem,
  StatusVariant,
} from './dashboard.models';
import {
  MOCK_DASHBOARD_STATS,
  MOCK_ANALISES_RECENTES,
  MOCK_DISTRIBUICAO,
} from './dashboard.mock';

const SITUACAO_LABELS: Record<string, string> = {
  APROVADA: 'Aprovada',
  ATENCAO: 'Atenção',
  SUSPEITA: 'Suspeita',
  FRAUDE_CONFIRMADA: 'Fraude Confirmada',
};

const SITUACAO_VARIANT: Record<string, StatusVariant> = {
  APROVADA: 'success',
  ATENCAO: 'warning',
  SUSPEITA: 'danger',
  FRAUDE_CONFIRMADA: 'danger',
};

const DASHBOARD_ICONS: Record<string, string> = {
  total: '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"></path><polyline points="14 2 14 8 20 8"></polyline></svg>',
  aprovadas: '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>',
  atencao: '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>',
  suspeitas: '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12.01" y2="8"></line><line x1="12" y1="12" x2="12.01" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>',
};

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink,
    BadgeComponent,
    EmptyStateComponent,
    ButtonComponent,
  ],
  templateUrl: './dashboard.page.html',
  styleUrl: './dashboard.page.css',
})
export class DashboardPage {
  readonly stats: DashboardStats = MOCK_DASHBOARD_STATS;
  readonly analises: AnaliseRecente[] = MOCK_ANALISES_RECENTES;
  readonly distribuicao: DistribuicaoItem[] = MOCK_DISTRIBUICAO;

  readonly situacaoLabel = (situacao: string): string =>
    SITUACAO_LABELS[situacao] ?? situacao;

  readonly situacaoVariant = (situacao: string): StatusVariant =>
    SITUACAO_VARIANT[situacao] ?? 'default';

  readonly totalDistribuicao = (): number =>
    this.distribuicao.reduce((acc, item) => acc + item.valor, 0);

  readonly barWidth = (valor: number): number => {
    const total = this.totalDistribuicao();
    return total > 0 ? Math.round((valor / total) * 100) : 0;
  };

  readonly mockNotice = () =>
    'Os dados exibidos são demonstrativos (mock) e não representam informações reais do banco de dados.';

  readonly iconFor = (key: string): string =>
    DASHBOARD_ICONS[key] || '';
}
