import { CommonModule } from '@angular/common';
import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-search-field',
  imports: [CommonModule],
  template: `
    <div class="search-field">
      <span class="search-field__icon" aria-hidden="true">🔍</span>
      <input
        type="search"
        class="search-field__input"
        [id]="id()"
        [placeholder]="placeholder()"
        [value]="value()"
        (input)="change.emit($any($event.target).value)"
        (keydown.enter)="submit.emit()"
        role="search"
        aria-label="buscar"
      />
      <button
        *ngIf="value() && clearable()"
        app-button
        variant="ghost"
        size="sm"
        class="search-field__clear"
        (clicked)="clear.emit()"
      >
        Limpar
      </button>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        width: 100%;
        max-width: 320px;
      }
      .search-field {
        position: relative;
        display: flex;
        align-items: center;
      }
      .search-field__icon {
        position: absolute;
        left: var(--space-3);
        color: var(--color-gray-400);
        font-size: 1.125rem;
      }
      .search-field__input {
        width: 100%;
        padding: var(--space-3) var(--space-4) var(--space-3) 2.5rem;
        font-size: var(--font-size-sm);
        border: 1px solid var(--color-gray-300);
        border-radius: var(--border-radius);
        background: var(--color-white);
      }
      .search-field__input:focus {
        border-color: var(--color-primary);
        box-shadow: 0 0 0 3px rgba(11, 31, 51, 0.15);
        outline: none;
      }
      .search-field__clear {
        position: absolute;
        right: var(--space-3);
        padding: var(--space-2);
      }
    `,
  ],
})
export class SearchFieldComponent {
  readonly id = input<string>('');
  readonly placeholder = input<string>('Buscar...');
  readonly value = input<string>('');
  readonly clearable = input<boolean>(true);
  readonly change = output<string>();
  readonly submit = output<void>();
  readonly clear = output<void>();
}
