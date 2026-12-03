import { Component, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ButtonComponent } from '../button/button.component';

export interface DataTableColumn<T = unknown> {
  key: string;
  label: string;
  sortable?: boolean;
  width?: string | number;
  format?: (value: unknown) => string;
}

@Component({
  selector: 'app-data-table',
  imports: [CommonModule, ButtonComponent],
  template: `
    <div class="table-wrapper" role="region" aria-label="tabela de dados">
      <table class="data-table">
        <thead>
          <tr>
            <th
              *ngFor="let col of columns()"
              [style.width.px]="col.width ? +col.width : null"
              [class.sortable]="col.sortable"
              (click)="col.sortable ? sort.emit(col.key) : null"
            >
              {{ col.label }}
              <span *ngIf="sortKey() === col.key" class="sort-indicator">
                {{ sortDir() === 'asc' ? '▲' : '▼' }}
              </span>
            </th>
            <th *ngIf="showRowActions()" class="actions">Ações</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let row of rows(); trackBy: trackByRow">
            <td *ngFor="let col of columns()">
              {{
                col.format
                  ? col.format(getValue(row, col.key))
                  : formatCell(getValue(row, col.key))
              }}
            </td>
            <td *ngIf="showRowActions()" class="actions">
              <button
                app-button
                variant="outline"
                size="sm"
                (click)="rowAction.emit(row)"
                class="action-btn"
              >
                Ver
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .sortable {
        cursor: pointer;
      }
      .sort-indicator {
        margin-left: 0.375rem;
        font-size: 0.75rem;
        opacity: 0.7;
      }
      td.actions {
        width: 110px;
      }
      .action-btn {
        width: 100%;
      }
    `,
  ],
})
export class DataTableComponent<T = unknown> {
  readonly columns = input<DataTableColumn<T>[]>([]);
  readonly rows = input<T[]>([]);
  readonly showRowActions = input<boolean>(false);
  readonly sortKey = input<string>('');
  readonly sortDir = input<'asc' | 'desc'>('asc');
  readonly sort = output<string>();
  readonly rowAction = output<T>();

  protected trackByRow = (_index: number, row: T) => row as unknown;

  protected getValue(row: T, key: string): unknown {
    let value: unknown = row;
    for (const segment of key.split('.')) {
      if (typeof value !== 'object' || value === null || !(segment in value)) {
        return null;
      }
      value = (value as Record<string, unknown>)[segment];
    }
    return value;
  }

  protected formatCell(value: unknown): string {
    return value == null ? '' : String(value);
  }
}
