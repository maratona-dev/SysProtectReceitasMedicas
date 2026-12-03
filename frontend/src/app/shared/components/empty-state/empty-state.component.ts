import { Component, input } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  imports: [],
  template: `
    <div class="empty-state" role="status" aria-label="estado vazio">
      <div class="empty-state__icon" aria-hidden="true">{{ icon() }}</div>
      <h2 class="empty-state__title">{{ title() }}</h2>
      <p class="empty-state__message">{{ message() }}</p>
      <ng-content select="[action]"></ng-content>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .empty-state__icon {
        font-size: 3rem;
        margin-bottom: var(--space-4, 1rem);
        opacity: 0.5;
      }
    `,
  ],
})
export class EmptyStateComponent {
  readonly icon = input<string>('📭');
  readonly title = input<string>('Nenhum registro encontrado');
  readonly message = input<string>('Não há itens para exibir.');
}
