import { CommonModule } from '@angular/common';
import { Component, inject, signal, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ReceitaService } from './services/receita.service';
import { ReceitaResponse, SituacaoAnalise } from './models/receita.models';
import { AuthService } from '../../core/auth/auth.service';
import { ToastService } from '../../shared/services/toast.service';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { BadgeComponent } from '../../shared/components/badge/badge.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../shared/components/error-state/error-state.component';
import { SkeletonComponent } from '../../shared/components/skeleton/skeleton.component';
import { EnumCatalogService } from '../admin/enum-catalog.service';

@Component({
  selector: 'app-receita-detail',
  imports: [
    CommonModule,
    RouterLink,
    FormsModule,
    PageHeaderComponent,
    BadgeComponent,
    EmptyStateComponent,
    ErrorStateComponent,
    SkeletonComponent,
  ],
  template: `
    <div class="receita-detail">
      <div *ngIf="loading()" class="skeleton-list">
        @for (i of [0,1,2,3]; track i) {
          <app-skeleton class="skeleton--text" [width]="100" [height]="16"></app-skeleton>
          <app-skeleton class="skeleton--text" [width]="60" [height]="16"></app-skeleton>
        }
      </div>

      <app-empty-state
        *ngIf="!loading() && error() === null && !receita()"
        title="Receita não encontrada"
        message="A receita informada não existe."
      >
        <button app-button variant="primary" routerLink="/receitas" slot="action">
          Voltar à lista
        </button>
      </app-empty-state>

      <app-error-state
        *ngIf="error() !== null"
        title="Erro ao carregar receita"
        [message]="error()?.message || 'Tente novamente.'"
        (retry)="load(receitaId())"
      ></app-error-state>
      <div *ngIf="enumError()" class="alert alert-warning" role="status">{{ enumError() }}</div>

      <app-page-header *ngIf="receita() && !loading() && error() === null" title="Receita" [subtitle]="receita()!.codigoReceita">
        <div slot="actions">
          <button app-button variant="outline" routerLink="/receitas">Voltar</button>
          <button app-button variant="primary" routerLink="/receitas">Nova receita</button>
        </div>
      </app-page-header>

      <div class="receita__card" *ngIf="receita() && !loading() && error() === null">
        <div class="receita__grid">
          <div class="receita__field">
            <label class="receita__label">Código</label>
            <div class="receita__value mono">{{ receita()!.codigoReceita }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Hash do conteúdo</label>
            <div class="receita__value mono">{{ receita()!.hashConteudo }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Data de emissão</label>
            <div class="receita__value">{{ receita()!.dataEmissao | slice:0:16 }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Data de validade</label>
            <div class="receita__value">{{ receita()!.dataValidade | slice:0:10 }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Situação de análise</label>
            <div>
              <app-badge [variant]="badgeVariant(receita()!.situacaoAnalise)">
                {{ receita()!.descricaoSituacao || situationLabel(receita()!.situacaoAnalise) }}
              </app-badge>
            </div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Assinatura válida</label>
            <div class="receita__value">{{ receita()!.assinaturaValida ? 'Sim' : 'Não' }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Validade OK</label>
            <div class="receita__value">{{ receita()!.validadeOk ? 'Sim' : 'Não' }}</div>
          </div>
        </div>

        <div class="receita__section">
          <h3 class="receita__section-title">Paciente</h3>
          <div class="receita__field">
            <label class="receita__label">Nome</label>
            <div class="receita__value">{{ receita()!.paciente.nome }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">CPF</label>
            <div class="receita__value mono">{{ receita()!.paciente.cpf }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Data nascimento</label>
            <div class="receita__value">{{ receita()!.paciente.dataNascimento | slice:0:10 }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Ativo</label>
            <div class="receita__value">{{ receita()!.paciente.ativo ? 'Sim' : 'Não' }}</div>
          </div>
        </div>

        <div class="receita__section">
          <h3 class="receita__section-title">Médico</h3>
          <div class="receita__field">
            <label class="receita__label">Nome</label>
            <div class="receita__value">{{ receita()!.medico.nome }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">CRM</label>
            <div class="receita__value mono">{{ receita()!.medico.crm }} - {{ receita()!.medico.ufCrm }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">Especialidade</label>
            <div class="receita__value">{{ receita()!.medico.especialidade }}</div>
          </div>
          <div class="receita__field">
            <label class="receita__label">CRM ativo</label>
            <div class="receita__value">{{ receita()!.medico.crmAtivo ? 'Sim' : 'Não' }}</div>
          </div>
        </div>

        <div class="receita__section">
          <h3 class="receita__section-title">Itens da receita</h3>
          <table class="data-table">
            <thead>
              <tr>
                <th>Medicamento</th>
                <th>Dosagem</th>
                <th>Quantidade</th>
                <th>Posologia</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let item of receita()!.itens">
                <td>{{ item.medicamentoNome }}</td>
                <td class="mono">{{ item.dosagemPrescrita }}</td>
                <td class="mono">{{ item.quantidade }}</td>
                <td>{{ item.posologia || '—' }}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="receita__section" *ngIf="receita()!.fraudes.length > 0">
          <h3 class="receita__section-title">Fraudes associadas</h3>
          <table class="data-table">
            <thead>
              <tr>
                <th>Tipo</th>
                <th>Severidade</th>
                <th>Detecção</th>
                <th>Resolvida</th>
              </tr>
            </thead>
            <tbody>
              <tr *ngFor="let f of receita()!.fraudes">
                <td>{{ f.descricaoTipoFraude }}</td>
                <td class="mono">{{ f.severidade }}</td>
                <td class="mono">{{ f.dataDeteccao | slice:0:16 }}</td>
                <td>
                  <app-badge [variant]="f.resolvida ? 'success' : 'warning'">
                    {{ f.resolvida ? 'Sim' : 'Não' }}
                  </app-badge>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <section class="receita__section review-controls" *ngIf="authService.hasRole('ADMIN')">
          <h3 class="receita__section-title">Revisão administrativa</h3>
          <p>Atualize a situação da análise. O sistema não oferece exclusão de receitas.</p>
          <div class="review-controls__row">
            <label for="review-situation">Situação</label>
            <select
              id="review-situation"
              class="form-select"
              [(ngModel)]="selectedSituation"
              [ngModelOptions]="{ standalone: true }"
            >
              <option *ngFor="let option of situationOptions()" [ngValue]="option.value">
                {{ option.label }}
              </option>
            </select>
            <button
              type="button"
              class="btn btn-primary"
              [disabled]="savingSituation() || selectedSituation === receita()!.situacaoAnalise"
              (click)="updateSituation()"
            >
              {{ savingSituation() ? 'Salvando…' : 'Salvar situação' }}
            </button>
          </div>
        </section>

        <div class="receita__actions">
          <button app-button variant="outline" routerLink="/receitas">Voltar à lista</button>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .receita-detail {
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
      .receita__card {
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
        padding: var(--space-6);
        box-shadow: var(--shadow-sm);
      }
      .receita__grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: var(--space-4);
        margin-bottom: var(--space-6);
      }
      @media (max-width: 1024px) {
        .receita__grid {
          grid-template-columns: repeat(2, 1fr);
        }
      }
      @media (max-width: 640px) {
        .receita__grid {
          grid-template-columns: 1fr;
        }
      }
      .receita__field {
        display: flex;
        flex-direction: column;
        gap: var(--space-1);
      }
      .receita__label {
        font-size: var(--font-size-xs);
        font-weight: var(--font-weight-semibold);
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--color-gray-500);
      }
      .receita__value {
        font-size: var(--font-size-sm);
        color: var(--color-gray-800);
      }
      .mono {
        font-family: var(--font-mono, ui-monospace);
      }
      .receita__section {
        margin-top: var(--space-6);
      }
      .receita__section:first-child {
        margin-top: 0;
      }
      .receita__section-title {
        font-size: var(--font-size-lg);
        margin: 0 0 var(--space-3) 0;
        color: var(--color-primary);
      }
      table.data-table {
        width: 100%;
      }
      .receita__actions {
        margin-top: var(--space-6);
        display: flex;
        gap: var(--space-3);
      }
      .review-controls {
        padding: var(--space-4);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius);
        background: var(--color-gray-50);
      }
      .review-controls > p {
        margin-bottom: var(--space-3);
        color: var(--color-gray-600);
        font-size: var(--font-size-sm);
      }
      .review-controls__row {
        display: flex;
        align-items: center;
        gap: var(--space-3);
      }
      .review-controls__row label { font-weight: var(--font-weight-semibold); }
      .review-controls__row select { max-width: 22rem; }
      @media (max-width: 640px) {
        .review-controls__row { align-items: stretch; flex-direction: column; }
        .review-controls__row select { max-width: none; }
      }
    `,
  ],
})
export class ReceitaDetailPageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly receitaService = inject(ReceitaService);
  private readonly enumCatalogService = inject(EnumCatalogService);
  readonly authService = inject(AuthService);
  private readonly toast = inject(ToastService);

  readonly loading = signal(false);
  readonly error = signal<{ message: string } | null>(null);
  readonly receita = signal<ReceitaResponse | null>(null);
  readonly savingSituation = signal(false);
  readonly situationOptions = signal<{ value: SituacaoAnalise; label: string }[]>([]);
  readonly situationLabels = signal<Record<string, string>>({});
  readonly enumError = signal('');
  private readonly receitaId = signal<string>('');
  selectedSituation: SituacaoAnalise = 'NORMAL';

  ngOnInit(): void {
    this.enumCatalogService.listar().subscribe({
      next: (catalog) => {
        this.situationLabels.set(
          Object.fromEntries(catalog.situacoesAnalise.map((item) => [item.codigo, item.descricao])),
        );
        this.situationOptions.set(catalog.situacoesAnalise.map((item) => ({
          value: item.codigo as SituacaoAnalise,
          label: item.descricao,
        })));
      },
      error: () => this.enumError.set('Não foi possível carregar as opções de situação da receita.'),
    });
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.receitaId.set(id);
      this.load(id);
    }
  }

  load(id: string): void {
    this.loading.set(true);
    this.error.set(null);
    this.receitaService.buscarPorId(id).subscribe({
      next: (receita) => {
        this.receita.set(receita);
        this.selectedSituation = receita.situacaoAnalise;
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set({ message: err.message || 'Erro ao carregar receita' });
        this.loading.set(false);
      },
    });
  }

  updateSituation(): void {
    const receita = this.receita();
    if (!receita || this.savingSituation()) return;

    this.savingSituation.set(true);
    this.receitaService
      .atualizarSituacao(receita.id, { situacaoAnalise: this.selectedSituation })
      .subscribe({
        next: (updated) => {
          this.receita.set(updated);
          this.selectedSituation = updated.situacaoAnalise;
          this.toast.success('Situação atualizada', 'A revisão foi salva.');
          this.savingSituation.set(false);
        },
        error: (error: { message?: string }) => {
          this.toast.error('Falha ao atualizar', error.message || 'Tente novamente.');
          this.savingSituation.set(false);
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
