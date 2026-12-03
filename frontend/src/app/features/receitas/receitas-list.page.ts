import { Component, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { ReceitaService } from './services/receita.service';
import { QueryParams } from '../../core/models/query-params.model';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { SearchFieldComponent } from '../../shared/components/search-field/search-field.component';
import { ButtonComponent } from '../../shared/components/button/button.component';
import { DataTableComponent } from '../../shared/components/data-table/data-table.component';
import { PaginationComponent } from '../../shared/components/pagination/pagination.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ErrorStateComponent } from '../../shared/components/error-state/error-state.component';
import { SkeletonComponent } from '../../shared/components/skeleton/skeleton.component';
import { ReceitaResponse } from './models/receita.models';
import { EnumCatalogService } from '../admin/enum-catalog.service';

@Component({
  selector: 'app-receitas-list',
  imports: [
    CommonModule,
    RouterLink,
    PageHeaderComponent,
    SearchFieldComponent,
    ButtonComponent,
    DataTableComponent,
    PaginationComponent,
    EmptyStateComponent,
    ErrorStateComponent,
    SkeletonComponent,
  ],
  template: `
    <div class="receitas-list">
      <app-page-header
        title="Receitas Médicas"
        subtitle="Cadastro, consulta e análise de receitas"
      >
        <div slot="actions">
          <button app-button variant="primary" routerLink="/receitas/nova">
            Nova receita
          </button>
        </div>
      </app-page-header>
      <div *ngIf="enumError()" class="alert alert-warning" role="status">{{ enumError() }}</div>

      <app-search-field
        [value]="searchTerm()"
        (change)="onSearchChange($event)"
        placeholder="Buscar código da receita..."
      ></app-search-field>

      <div *ngIf="loading()" class="skeleton-list">
        @for (i of [0,1,2,3]; track i) {
          <app-skeleton class="skeleton--text" [width]="100" [height]="16"></app-skeleton>
          <app-skeleton class="skeleton--text" [width]="60" [height]="16"></app-skeleton>
        }
      </div>

      <app-empty-state
        *ngIf="!loading() && listError() === null && receitas().length === 0"
        title="Nenhuma receita encontrada"
        message="Não há receitas cadastradas ou nenhum resultado corresponde ao filtro."
      >
        <button app-button variant="primary" routerLink="/receitas/nova" slot="action">
          Cadastrar primeira receita
        </button>
      </app-empty-state>

      <app-error-state
        *ngIf="listError() !== null"
        title="Erro ao carregar receitas"
        [message]="listError()?.message || 'Tente novamente.'"
        (retry)="load()"
      ></app-error-state>

      <div *ngIf="!loading() && listError() === null && receitas().length > 0">
        <app-data-table
          [columns]="columns()"
          [rows]="receitas()"
          [showRowActions]="true"
          [sortKey]="sortKey()"
          [sortDir]="sortDir()"
          (sort)="onSort($event)"
          (rowAction)="verReceita($event)"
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
      .receitas-list {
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
      .action-btn {
        width: 100%;
      }
    `,
  ],
})
export class ReceitasListPageComponent {
  private readonly receitaService = inject(ReceitaService);
  private readonly router = inject(Router);
  private readonly enumCatalogService = inject(EnumCatalogService);

  readonly loading = signal(false);
  readonly listError = signal<{ message: string } | null>(null);
  readonly receitas = signal<ReceitaResponse[]>([]);
  readonly searchTerm = signal<string>('');
  readonly page = signal(0);
  readonly pageSize = signal(20);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly sortKey = signal('dataEmissao');
  readonly sortDir = signal<'asc' | 'desc'>('desc');
  readonly situationLabels = signal<Record<string, string>>({});
  readonly enumError = signal('');

  readonly columns = computed(() => [
    { key: 'codigoReceita', label: 'Código', width: 120 },
    { key: 'paciente.nome', label: 'Paciente' },
    { key: 'medico.nome', label: 'Médico' },
    { key: 'dataValidade', label: 'Validade', width: 110 },
    {
      key: 'situacaoAnalise',
      label: 'Situação',
      width: 160,
      format: (value: unknown) => this.situationLabels()[String(value)] ?? String(value ?? ''),
    },
    { key: 'assinaturaValida', label: 'Assinatura', width: 100, format: (value: unknown) => value === true ? 'Sim' : 'Não' },
    { key: 'validadeOk', label: 'Validade OK', width: 100, format: (value: unknown) => value === true ? 'Sim' : 'Não' },
  ]);

  constructor() {
    this.enumCatalogService.listar().subscribe({
      next: (catalog) => this.situationLabels.set(
        Object.fromEntries(catalog.situacoesAnalise.map((item) => [item.codigo, item.descricao])),
      ),
      error: () => this.enumError.set('Não foi possível carregar as descrições das situações.'),
    });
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
    const filters = this.searchTerm() ? { codigoReceita: this.searchTerm() } : undefined;

    this.receitaService.listar(params, filters).subscribe({
      next: (page) => {
        this.receitas.set(page.content ?? []);
        this.total.set(page.totalElements ?? 0);
        this.totalPages.set(page.totalPages ?? 0);
        this.loading.set(false);
      },
      error: (err) => {
        this.listError.set({ message: err.message || 'Erro ao carregar receitas' });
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

  verReceita(row: ReceitaResponse): void {
    this.router.navigate(['/receitas', row.id]);
  }

}
