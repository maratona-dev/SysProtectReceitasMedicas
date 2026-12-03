import { Component, input, output } from '@angular/core';
import { ButtonComponent } from '../button/button.component';

/**
 * Componente de paginação.
 *
 * O `page` é 0-based (alinhado ao Spring Pageable do backend).
 * Na exibição, apresenta page + 1 para o usuário final.
 */
@Component({
  selector: 'app-pagination',
  imports: [ButtonComponent],
  template: `
    <div class="pagination" aria-label="paginação">
      <div class="pagination__summary">
        {{ from() }} a {{ to() }} de {{ total() }} registros
      </div>
      <div class="pagination__controls">
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() === 0"
          (clicked)="changePage.emit(0)"
        >
          Início
        </button>
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() === 0"
          (clicked)="changePage.emit(page() - 1)"
        >
          Anterior
        </button>
        @for (p of pages(); track p) {
          <button
            app-button
            variant="outline"
            size="sm"
            [class.pagination__button--active]="p === page()"
            (clicked)="changePage.emit(p)"
          >
            {{ p + 1 }}
          </button>
        }
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() >= totalPages() - 1"
          (clicked)="changePage.emit(page() + 1)"
        >
          Próximo
        </button>
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() >= totalPages() - 1"
          (clicked)="changePage.emit(totalPages() - 1)"
        >
          Fim
        </button>
      </div>
    </div>
  `,
  styles: [],
})
export class PaginationComponent {
  readonly page = input<number>(0);
  readonly pageSize = input<number>(20);
  readonly total = input<number>(0);
  readonly totalPages = input<number>(1);
  readonly changePage = output<number>();

  protected from(): number {
    if (this.total() === 0 || this.totalPages() === 0) return 0;
    return this.page() * this.pageSize() + 1;
  }

  protected to(): number {
    return Math.min((this.page() + 1) * this.pageSize(), this.total());
  }

  protected pages(): number[] {
    const total = this.totalPages();
    const current = this.page();
    const pages: number[] = [];
    for (
      let i = Math.max(0, current - 2);
      i <= Math.min(total - 1, current + 2);
      i++
    ) {
      pages.push(i);
    }
    return pages;
  }
}
