import { Component, input, output } from '@angular/core';
import { ButtonComponent } from '../button/button.component';

@Component({
  selector: 'app-error-state',
  imports: [ButtonComponent],
  template: `
    <div class="error-state" role="alert" aria-label="erro">
      <div class="error-state__icon" aria-hidden="true">⚠</div>
      <h2 class="error-state__title">{{ title() }}</h2>
      <p class="error-state__message">{{ message() }}</p>
      <button
        app-button
        variant="primary"
        (clicked)="retry.emit()"
        class="retry-btn"
      >
        Tentar novamente
      </button>
      <ng-content select="[action]"></ng-content>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .retry-btn {
        margin-top: var(--space-4, 1rem);
      }
    `,
  ],
})
export class ErrorStateComponent {
  readonly title = input<string>('Erro ao carregar');
  readonly message = input<string>('Tente novamente ou entre em contato com o suporte.');
  readonly retry = output<void>();
}
