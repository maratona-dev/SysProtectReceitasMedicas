import { CommonModule } from '@angular/common';
import { Component, inject, signal, computed } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { ReceitaService } from '../receitas/services/receita.service';
import { FraudeService } from '../fraudes/services/fraude.service';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { BadgeComponent } from '../../shared/components/badge/badge.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../shared/components/error-state/error-state.component';
import { SkeletonComponent } from '../../shared/components/skeleton/skeleton.component';
import { EnumCatalogService } from '../admin/enum-catalog.service';

@Component({
  selector: 'app-dashboard',
  imports: [
    CommonModule,
    RouterLink,
    PageHeaderComponent,
    BadgeComponent,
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
      <div *ngIf="isAdmin() && enumError()" class="alert alert-warning" role="status">{{ enumError() }}</div>

      <section *ngIf="!isAdmin()" class="user-home">
        <div class="user-home__copy">
          <span class="user-home__eyebrow">Envio seguro de documentos</span>
          <h1>Analise sua receita médica</h1>
          <p>
            Envie uma foto legível. O OCR preenche os dados encontrados para você revisar
            antes de cadastrar e encaminhar para análise.
          </p>
          <a class="btn btn-primary" routerLink="/ocr">Enviar foto da receita</a>
        </div>
        <div class="user-home__steps">
          <div><span>01</span><strong>Fotografe</strong><small>Use uma imagem clara e completa.</small></div>
          <div><span>02</span><strong>Revise</strong><small>Confira os campos lidos antes de salvar.</small></div>
          <div><span>03</span><strong>Acompanhe</strong><small>A API encaminha o cadastro para análise.</small></div>
        </div>
      </section>

      <ng-container *ngIf="isAdmin()">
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
      </ng-container>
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
      .user-home {
        display: grid;
        grid-template-columns: minmax(0, 1.3fr) minmax(16rem, 0.7fr);
        gap: var(--space-8);
        align-items: center;
        min-height: 65vh;
        padding: clamp(1.5rem, 4vw, 4rem);
        color: #fff;
        background:
          radial-gradient(ellipse at 85% 20%, rgba(74, 111, 165, .42), transparent 35%),
          linear-gradient(135deg, #0b1f33, #123b66);
        border-radius: 1.5rem;
        box-shadow: var(--shadow-md);
      }
      .user-home__copy { max-width: 42rem; }
      .user-home__eyebrow {
        display: inline-block;
        margin-bottom: var(--space-4);
        color: #b7d4f4;
        font-size: var(--font-size-xs);
        font-weight: var(--font-weight-bold);
        letter-spacing: .12em;
        text-transform: uppercase;
      }
      .user-home h1 { color: #fff; font-size: clamp(2rem, 5vw, 3.5rem); }
      .user-home p {
        max-width: 40rem;
        margin: var(--space-4) 0 var(--space-6);
        color: rgba(255,255,255,.78);
      }
      .user-home__steps {
        display: grid;
        gap: var(--space-3);
      }
      .user-home__steps > div {
        display: grid;
        grid-template-columns: 2rem 1fr;
        gap: .1rem var(--space-3);
        padding: var(--space-4);
        border: 1px solid rgba(255,255,255,.16);
        border-radius: var(--border-radius-md);
        background: rgba(255,255,255,.08);
      }
      .user-home__steps span {
        grid-row: span 2;
        color: #b7d4f4;
        font: var(--font-weight-bold) var(--font-size-sm) var(--font-mono);
      }
      .user-home__steps strong { color: #fff; }
      .user-home__steps small { color: rgba(255,255,255,.7); }
      @media (max-width: 800px) {
        .user-home { grid-template-columns: 1fr; min-height: auto; }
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
  private readonly enumCatalogService = inject(EnumCatalogService);
  readonly authService = inject(AuthService);
  readonly isAdmin = computed(() => this.authService.hasRole('ADMIN'));

  readonly receitasLoading = signal(false);
  readonly receitasError = signal<{ message: string } | null>(null);
  readonly recentReceitas = signal<ReceitaItem[]>([]);

  readonly fraudesLoading = signal(false);
  readonly fraudesError = signal<{ message: string } | null>(null);
  readonly recentFraudes = signal<FraudeItem[]>([]);
  readonly situationLabels = signal<Record<string, string>>({});
  readonly enumError = signal('');

  readonly stats = computed(() => ({
    totalReceitas: this.recentReceitas().length,
    receitasHoje: 0,
    totalFraudes: this.recentFraudes().length,
    aguardando: this.recentReceitas().filter(
      (r) => r.situacaoAnalise === 'SUSPEITA' || r.situacaoAnalise === 'FRAUDE_A_CONFIRMAR'
    ).length,
  }));

  constructor() {
    if (this.isAdmin()) {
      this.enumCatalogService.listar().subscribe({
        next: (catalog) => this.situationLabels.set(
          Object.fromEntries(catalog.situacoesAnalise.map((item) => [item.codigo, item.descricao])),
        ),
        error: () => this.enumError.set('Não foi possível carregar as descrições das situações.'),
      });
      this.loadReceitas();
      this.loadFraudes();
    }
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
    return this.situationLabels()[s] ?? s;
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
