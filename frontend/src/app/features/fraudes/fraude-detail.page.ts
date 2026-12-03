import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FraudeService } from './services/fraude.service';
import { FraudeResponse } from './models/fraude.models';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { BadgeComponent } from '../../shared/components/badge/badge.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../shared/components/error-state/error-state.component';
import { SkeletonComponent } from '../../shared/components/skeleton/skeleton.component';
import { EnumCatalogService } from '../admin/enum-catalog.service';

@Component({
  selector: 'app-fraude-detail',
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
    <div class="fraude-detail">
      <div *ngIf="loading()" class="skeleton-list">
        @for (i of [0,1,2]; track i) {
          <app-skeleton class="skeleton--text" [width]="100" [height]="16"></app-skeleton>
          <app-skeleton class="skeleton--text" [width]="60" [height]="16"></app-skeleton>
        }
      </div>

      <app-empty-state
        *ngIf="!loading() && error() === null && !fraude()"
        title="Fraude não encontrada"
        message="A ocorrência de fraude informada não existe."
      >
        <button app-button variant="primary" routerLink="/fraudes" slot="action">
          Voltar à lista
        </button>
      </app-empty-state>

      <app-error-state
        *ngIf="error() !== null"
        title="Erro ao carregar fraude"
        [message]="error()?.message || 'Tente novamente.'"
        (retry)="load(fraudeId())"
      ></app-error-state>
      <div *ngIf="enumError()" class="alert alert-warning" role="status">{{ enumError() }}</div>

      <app-page-header *ngIf="fraude() && !loading() && error() === null" title="Fraude" [subtitle]="fraude()!.descricaoTipoFraude">
        <div slot="actions">
          <button app-button variant="outline" routerLink="/fraudes">Voltar</button>
        </div>
      </app-page-header>

      <div class="fraude__card" *ngIf="fraude() && !loading() && error() === null">
        <div class="fraude__grid">
          <div class="fraude__field">
            <label class="fraude__label">Receita</label>
            <div class="fraude__value mono">{{ fraude()!.receitaId }}</div>
          </div>
          <div class="fraude__field">
            <label class="fraude__label">Tipo de fraude</label>
            <div class="fraude__value">{{ fraude()!.descricaoTipoFraude }}</div>
          </div>
          <div class="fraude__field">
            <label class="fraude__label">Categoria</label>
            <div class="fraude__value">{{ categoryLabels()[fraude()!.tipoFraude] || fraude()!.tipoFraude }}</div>
          </div>
          <div class="fraude__field">
            <label class="fraude__label">Severidade</label>
            <div class="fraude__value mono">{{ fraude()!.severidade }} / 5</div>
          </div>
          <div class="fraude__field">
            <label class="fraude__label">Data de detecção</label>
            <div class="fraude__value">{{ fraude()!.dataDeteccao | slice:0:16 }}</div>
          </div>
          <div class="fraude__field">
            <label class="fraude__label">Resolvida</label>
            <div class="fraude__value">{{ fraude()!.resolvida ? 'Sim' : 'Não' }}</div>
          </div>
        </div>

        <div class="fraude__field">
          <label class="fraude__label">Detalhes da evidência</label>
          <div class="fraude__value fraude__evidence">{{ fraude()!.detalhesEvidencia || '—' }}</div>
        </div>

        <div class="fraude__actions">
          <button app-button variant="outline" routerLink="/fraudes">Voltar à lista</button>
          <button
            app-button
            variant="outline"
            size="sm"
            (click)="toggleResolucao()"
          >
            {{ fraude()!.resolvida ? 'Marcar como não resolvida' : 'Marcar como resolvida' }}
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .fraude-detail {
        display: flex;
        flex-direction: column;
        gap: var(--space-4);
      }
      .skeleton-list {
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
        padding: var(--space-4) 0;
      }
      .fraude__card {
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
        padding: var(--space-6);
        box-shadow: var(--shadow-sm);
      }
      .fraude__grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: var(--space-4);
        margin-bottom: var(--space-4);
      }
      @media (max-width: 768px) {
        .fraude__grid {
          grid-template-columns: 1fr;
        }
      }
      .fraude__field {
        display: flex;
        flex-direction: column;
        gap: var(--space-1);
      }
      .fraude__label {
        font-size: var(--font-size-xs);
        font-weight: var(--font-weight-semibold);
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--color-gray-500);
      }
      .fraude__value {
        font-size: var(--font-size-sm);
        color: var(--color-gray-800);
      }
      .fraude__evidence {
        white-space: pre-wrap;
        font-family: var(--font-mono, ui-monospace);
        font-size: var(--font-size-xs);
        background: var(--color-gray-50);
        padding: var(--space-3);
        border-radius: var(--border-radius-sm);
        border: 1px solid var(--color-gray-100);
      }
      .mono {
        font-family: var(--font-mono, ui-monospace);
      }
      .fraude__actions {
        margin-top: var(--space-6);
        display: flex;
        gap: var(--space-3);
      }
    `,
  ],
})
export class FraudeDetailPageComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fraudeService = inject(FraudeService);
  private readonly enumCatalogService = inject(EnumCatalogService);

  readonly loading = signal(false);
  readonly error = signal<{ message: string } | null>(null);
  readonly fraude = signal<FraudeResponse | null>(null);
  readonly categoryLabels = signal<Record<string, string>>({});
  readonly enumError = signal('');
  private readonly fraudeId = signal<string>('');

  ngOnInit(): void {
    this.enumCatalogService.listar().subscribe({
      next: (catalog) => this.categoryLabels.set(
        Object.fromEntries(catalog.categoriasFraude.map((item) => [item.codigo, item.descricao])),
      ),
      error: () => this.enumError.set('Não foi possível carregar as descrições das categorias de fraude.'),
    });
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.fraudeId.set(id);
      this.load(id);
    }
  }

  load(id: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.fraudeService.buscarPorId(id).subscribe({
      next: (fraude) => {
        this.fraude.set(fraude);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set({ message: err.message || 'Erro ao carregar fraude' });
        this.loading.set(false);
      },
    });
  }

  toggleResolucao(): void {
    const f = this.fraude();
    if (!f) return;
    this.loading.set(true);
    this.fraudeService.atualizarResolucao(f.id, !f.resolvida).subscribe({
      next: (atualizada) => {
        this.fraude.set(atualizada);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set({ message: err.message || 'Erro ao atualizar resolução' });
        this.loading.set(false);
      },
    });
  }
}
