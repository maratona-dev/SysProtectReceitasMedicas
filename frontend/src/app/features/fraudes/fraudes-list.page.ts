import { CommonModule } from '@angular/common';
import { Component, inject, signal, computed } from '@angular/core';
import { Router } from '@angular/router';
import { FraudeService } from './services/fraude.service';

import { QueryParams } from '../../core/models/query-params.model';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { SearchFieldComponent } from '../../shared/components/search-field/search-field.component';
import { DataTableComponent } from '../../shared/components/data-table/data-table.component';
import { PaginationComponent } from '../../shared/components/pagination/pagination.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../shared/components/error-state/error-state.component';
import { SkeletonComponent } from '../../shared/components/skeleton/skeleton.component';
import { FraudeResponse, CategoriaFraude } from './models/fraude.models';

@Component({
  selector: 'app-fraudes-list',
  imports: [
    CommonModule,
    PageHeaderComponent,
    SearchFieldComponent,
    DataTableComponent,
    PaginationComponent,
    EmptyStateComponent,
    ErrorStateComponent,
    SkeletonComponent,
  ],
  template: `
    <div class="fraudes-list">
      <app-page-header
        title="Fraudes Detectadas"
        subtitle="Consulta e resolução de ocorrências de fraude"
      >
        <div slot="actions"></div>
      </app-page-header>

      <app-search-field
        [value]="searchTerm()"
        (change)="onSearchChange($event)"
        placeholder="Buscar por ID da receita..."
      ></app-search-field>

      <div *ngIf="loading()" class="skeleton-list">
        @for (i of [0,1,2,3]; track i) {
          <app-skeleton class="skeleton--text" [width]="100" [height]="16"></app-skeleton>
          <app-skeleton class="skeleton--text" [width]="60" [height]="16"></app-skeleton>
        }
      </div>

      <app-empty-state
        *ngIf="!loading() && listError() === null && fraudes().length === 0"
        title="Nenhuma fraude encontrada"
        message="Não há ocorrências de fraude registradas."
      />
      <app-error-state
        *ngIf="listError() !== null"
        title="Erro ao carregar fraudes"
        [message]="listError()?.message || 'Tente novamente.'"
        (retry)="load()"
      ></app-error-state>

      <div *ngIf="!loading() && listError() === null && fraudes().length > 0">
        <app-data-table
          [columns]="columns()"
          [rows]="fraudes()"
          [showRowActions]="true"
          [sortKey]="sortKey()"
          [sortDir]="sortDir()"
          (sort)="onSort($event)"
          (rowAction)="verFraude($event)"
        ></app-data-table>

        <app-pagination
          [page]="page()"
          [pageSize]="pageSize()"
          [total]="total()"
          [totalPages]="totalPages()"
          (changePage)="onPageChange($event)"
        ></app-pagination>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .fraudes-list {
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
    `,
  ],
})
export class FraudesListPageComponent {
  private readonly fraudeService = inject(FraudeService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly listError = signal<{ message: string } | null>(null);
  readonly fraudes = signal<FraudeResponse[]>([]);
  readonly searchTerm = signal<string>('');
  readonly page = signal(0);
  readonly pageSize = signal(20);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly sortKey = signal('dataDeteccao');
  readonly sortDir = signal<'asc' | 'desc'>('desc');

  readonly columns = computed(() => [
    { key: 'receitaId', label: 'Receita', width: 120 },
    { key: 'descricaoTipoFraude', label: 'Tipo de fraude' },
    { key: 'tipoFraude', label: 'Categoria', width: 140 },
    { key: 'severidade', label: 'Severidade', width: 80 },
    { key: 'dataDeteccao', label: 'Detecção', width: 150 },
    { key: 'resolvida', label: 'Resolvida', width: 90 },
  ]);

  constructor() {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.listError.set(null);
    const params: QueryParams = {
      page: this.page(),
      size: this.pageSize(),
      sort: `${this.sortKey()},${this.sortDir()}`,
    };
    const filters = this.searchTerm() ? { receitaId: this.searchTerm() } : undefined;

    this.fraudeService.listar(params, filters).subscribe({
      next: (page) => {
        this.fraudes.set(page.content ?? []);
        this.total.set(page.totalElements ?? 0);
        this.totalPages.set(page.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.listError.set({ message: err.message || 'Erro ao carregar fraudes' });
        this.loading.set(false);
      },
    });
  }

  onSearchChange(value: string): void {
    this.searchTerm.set(value);
    this.page.set(0);
    this.load();
  }

  onPageChange(page: number): void {
    this.page.set(page);
    this.load();
  }

  onSort(key: string): void {
    if (this.sortKey() === key) {
      this.sortDir.update((d) => (d === 'asc' ? 'desc' : 'asc'));
    } else {
      this.sortKey.set(key);
      this.sortDir.set('asc');
    }
    this.load();
  }

  verFraude(row: FraudeResponse): void {
    this.router.navigate(['/fraudes', row.id]);
  }

  protected formatCell(col: { key: string }, row: FraudeResponse): string {
    const value = (row as unknown as Record<string, unknown>)[col.key];
    if (col.key === 'tipoFraude') {
      return categoriaLabel(String(value));
    }
    if (col.key === 'resolvida') {
      return value === true ? 'Sim' : 'Não';
    }
    return value == null ? '' : String(value);
  }
}

function categoriaLabel(c: string): string {
  const labels: Record<CategoriaFraude, string> = {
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
  return labels[c as CategoriaFraude] || c;
}
