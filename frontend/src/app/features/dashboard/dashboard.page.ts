import { CommonModule } from '@angular/common';
import { Component, inject, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { ReceitaService } from '../receitas/services/receita.service';
import { FraudeService } from '../fraudes/services/fraude.service';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { BadgeComponent } from '../../shared/components/badge/badge.component';
import { ButtonComponent } from '../../shared/components/button/button.component';
import { AlertComponent } from '../../shared/components/alert/alert.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../shared/components/error-state/error-state.component';
import { SkeletonComponent } from '../../shared/components/skeleton/skeleton.component';

@Component({
  selector: 'app-dashboard',
  imports: [
    CommonModule,
    RouterLink,
    PageHeaderComponent,
    BadgeComponent,
    ButtonComponent,
    AlertComponent,
    EmptyStateComponent,
    ErrorStateComponent,
    SkeletonComponent,
  ],
  template: `
    <div class="dashboard">
      <app-page-header
        title="Dashboard"
        subtitle="Visão geral das receitas médicas"
      ></app-page-header>

      <app-alert *ngIf="infoNotice()" variant="info" [closable]="false">
        {{ infoNotice() }}
      </app-alert>

      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat__label">Receitas</div>
          <div class="stat__value">{{ stats().totalReceitas }}</div>
          <div class="stat__sub">Total cadastradas</div>
        </div>
        <div class="stat-card">
          <div class="stat__label">Receitas Hoje</div>
          <div class="stat__value">{{ stats().receitasHoje }}</div>
          <div class="stat__sub">Hoje</div>
        </div>
        <div class="stat-card">
          <div class="stat__label">Fraudes</div>
          <div class="stat__value">{{ stats().totalFraudes }}</div>
          <div class="stat__sub">Ocorrências detectadas</div>
        </div>
        <div class="stat-card">
          <div class="stat__label">Aguardando</div>
          <div class="stat__value">{{ stats().aguardando }}</div>
          <div class="stat__sub">Em análise</div>
        </div>
      </div>

      <div class="dashboard-grid">
        <section class="card">
          <h2 class="section__title">Receitas recentes</h2>
          <div *ngIf="receitasLoading()" class="skeleton-list">
            <app-skeleton class="skeleton--text" [width]="100" [height]="16"></app-skeleton>
            <app-skeleton class="skeleton--text" [width]="60" [height]="16"></app-skeleton>
          </div>
          <app-empty-state
            *ngIf="!receitasLoading() && receitasError() === null && recentReceitas().length === 0"
            title="Nenhuma receita"
            message="Ainda não há receitas cadastradas."
          >
            <button
              app-button
              variant="primary"
              routerLink="/receitas/nova"
              slot="action"
            >
              Cadastrar receita
            </button>
          </app-empty-state>
          <app-error-state
            *ngIf="receitasError() !== null"
            title="Erro ao carregar receitas"
            [message]="receitasError()?.message || 'Tente novamente.'"
            (retry)="loadReceitas()"
          ></app-error-state>
          <div *ngIf="receitasLoading() === false && receitasError() === null && recentReceitas().length > 0">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Paciente</th>
                  <th>Médico</th>
                  <th>Situação</th>
                  <th>Emissão</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let r of recentReceitas()">
                  <td class="mono">{{ r.codigoReceita }}</td>
                  <td>{{ r.paciente.nome }}</td>
                  <td>{{ r.medico.nome }}</td>
                  <td>
                    <app-badge [variant]="badgeVariant(r.situacaoAnalise)">
                      {{ situationLabel(r.situacaoAnalise) }}
                    </app-badge>
                  </td>
                  <td class="mono">{{ r.dataEmissao | slice:0:10 }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section class="card">
          <h2 class="section__title">Fraudes recentes</h2>
          <div *ngIf="fraudesLoading()" class="skeleton-list">
            <app-skeleton class="skeleton--text" [width]="100" [height]="16"></app-skeleton>
            <app-skeleton class="skeleton--text" [width]="60" [height]="16"></app-skeleton>
          </div>
          <app-empty-state
            *ngIf="!fraudesLoading() && fraudesError() === null && recentFraudes().length === 0"
            title="Sem fraudes detectadas"
            message="Nenhuma ocorrência de fraude foi registrada."
          />
          <app-error-state
            *ngIf="fraudesError() !== null"
            title="Erro ao carregar fraudes"
            [message]="fraudesError()?.message || 'Tente novamente.'"
            (retry)="loadFraudes()"
          ></app-error-state>
          <div *ngIf="fraudesLoading() === false && fraudesError() === null && recentFraudes().length > 0">
            <table class="data-table">
              <thead>
                <tr>
                  <th>Receita</th>
                  <th>Tipo</th>
                  <th>Severidade</th>
                  <th>Detecção</th>
                  <th>Resolvida</th>
                </tr>
              </thead>
              <tbody>
                <tr *ngFor="let f of recentFraudes()">
                  <td class="mono">{{ f.receitaId | slice:0:8 }}...</td>
                  <td>{{ f.descricaoTipoFraude }}</td>
                  <td class="mono">{{ f.severidade }}</td>
                  <td class="mono">{{ f.dataDeteccao | slice:0:10 }}</td>
                  <td>
                    <app-badge [variant]="f.resolvida ? 'success' : 'warning'">
                      {{ f.resolvida ? 'Sim' : 'Não' }}
                    </app-badge>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .dashboard {
        display: flex;
        flex-direction: column;
        gap: var(--space-6);
      }
      .stats-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: var(--space-4);
      }
      @media (max-width: 1024px) {
        .stats-grid {
          grid-template-columns: repeat(2, 1fr);
        }
      }
      @media (max-width: 640px) {
        .stats-grid {
          grid-template-columns: 1fr;
        }
      }
      .stat-card {
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-md);
        padding: var(--space-5);
        box-shadow: var(--shadow-sm);
        display: flex;
        flex-direction: column;
        gap: var(--space-1);
      }
      .stat__label {
        font-size: var(--font-size-xs);
        font-weight: var(--font-weight-semibold);
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--color-gray-500);
      }
      .stat__value {
        font-size: var(--font-size-2xl);
        font-weight: var(--font-weight-bold);
        color: var(--color-primary);
      }
      .stat__sub {
        font-size: var(--font-size-xs);
        color: var(--color-gray-400);
      }
      .dashboard-grid {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: var(--space-4);
      }
      @media (max-width: 768px) {
        .dashboard-grid {
          grid-template-columns: 1fr;
        }
      }
      .section__title {
        font-size: var(--font-size-lg);
        margin: 0 0 var(--space-3) 0;
        padding-bottom: var(--space-2);
        border-bottom: 1px solid var(--color-gray-100);
      }
      .skeleton-list {
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
        padding: var(--space-4) 0;
      }
      table.data-table {
        width: 100%;
      }
      .mono {
        font-family: var(--font-mono, ui-monospace);
        font-size: var(--font-size-sm);
      }
    `,
  ],
})
export class DashboardPageComponent {
  private readonly receitaService = inject(ReceitaService);
  private readonly fraudeService = inject(FraudeService);
  readonly authService = inject(AuthService);

  readonly receitasLoading = signal(false);
  readonly receitasError = signal<{ message: string } | null>(null);
  readonly recentReceitas = signal<ReceitaItem[]>([]);

  readonly fraudesLoading = signal(false);
  readonly fraudesError = signal<{ message: string } | null>(null);
  readonly recentFraudes = signal<FraudeItem[]>([]);

  protected infoNotice(): string | null {
    return 'Os dados abaixo são obtidos da API. Funcionalidades sem endpoint disponível são exibidas como estrutura aguardando implementação do backend.';
  }

  readonly stats = computed(() => ({
    totalReceitas: this.recentReceitas().length,
    receitasHoje: 0,
    totalFraudes: this.recentFraudes().length,
    aguardando: this.recentReceitas().filter(
      (r) => r.situacaoAnalise === 'SUSPEITA' || r.situacaoAnalise === 'FRAUDE_A_CONFIRMAR'
    ).length,
  }));

  constructor() {
    this.loadReceitas();
    this.loadFraudes();
  }

  loadReceitas(): void {
    this.receitasLoading.set(true);
    this.receitasError.set(null);
    this.receitaService
      .listar({ page: 0, size: 5, sort: 'dataEmissao,desc' })
      .subscribe({
        next: (page) => {
          this.recentReceitas.set(page.content ?? []);
          this.receitasLoading.set(false);
        },
        error: (err) => {
          this.receitasError.set({ message: err.message || 'Erro ao carregar receitas' });
          this.receitasLoading.set(false);
        },
      });
  }

  loadFraudes(): void {
    this.fraudesLoading.set(true);
    this.fraudesError.set(null);
    this.fraudeService
      .listar({ page: 0, size: 5, sort: 'dataDeteccao,desc' })
      .subscribe({
        next: (page) => {
          this.recentFraudes.set(page.content ?? []);
          this.fraudesLoading.set(false);
        },
        error: (err) => {
          this.fraudesError.set({ message: err.message || 'Erro ao carregar fraudes' });
          this.fraudesLoading.set(false);
        },
      });
  }

  protected situationLabel(s: string): string {
    const labels: Record<string, string> = {
      NORMAL: 'Normal',
      SUSPEITA: 'Suspeita',
      FRAUDE_A_CONFIRMAR: 'Fraude a Confirmar',
      FRAUDE_CONFIRMADA: 'Fraude Confirmada',
      FALSO_POSITIVO: 'Falso Positivo',
    };
    return labels[s] || s;
  }

  protected badgeVariant(s: string): 'default' | 'success' | 'warning' | 'error' | 'info' {
    switch (s) {
      case 'FRAUDE_CONFIRMADA':
        return 'error';
      case 'FRAUDE_A_CONFIRMAR':
      case 'SUSPEITA':
        return 'warning';
      case 'FALSO_POSITIVO':
        return 'info';
      default:
        return 'default';
    }
  }
}

interface ReceitaItem {
  codigoReceita: string;
  paciente: { nome: string };
  medico: { nome: string };
  situacaoAnalise: string;
  dataEmissao: string;
}

interface FraudeItem {
  receitaId: string;
  descricaoTipoFraude: string;
  severidade: number;
  dataDeteccao: string;
  resolvida: boolean;
}
