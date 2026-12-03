import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-pagination',
  imports: [],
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
          [disabled]="page() === 1"
          (clicked)="changePage.emit(1)"
        >
          Início
        </button>
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() === 1"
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
            {{ p }}
          </button>
        }
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() === totalPages()"
          (clicked)="changePage.emit(page() + 1)"
        >
          Próximo
        </button>
        <button
          app-button
          variant="ghost"
          size="sm"
          [disabled]="page() === totalPages()"
          (clicked)="changePage.emit(totalPages())"
        >
          Fim
        </button>
      </div>
    </div>
  `,
  styles: [],
})
export class PaginationComponent {
  readonly page = input<number>(1);
  readonly pageSize = input<number>(20);
  readonly total = input<number>(0);
  readonly totalPages = input<number>(1);
  readonly changePage = output<number>();

  protected from(): number {
    if (this.total() === 0) return 0;
    return (this.page() - 1) * this.pageSize() + 1;
  }

  protected to(): number {
    return Math.min(this.page() * this.pageSize(), this.total());
  }

  protected pages(): number[] {
    const total = this.totalPages();
    const current = this.page();
    const pages: number[] = [];
    for (let i = Math.max(1, current - 2); i <= Math.min(total, current + 2); i++) {
      pages.push(i);
    }
    return pages;
  }
}
