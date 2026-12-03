import { Component, input, output } from '@angular/core';
import { ButtonComponent } from '../button/button.component';

@Component({
  selector: 'app-confirm-dialog',
  imports: [ButtonComponent],
  template: `
    <div class="confirm__backdrop" (click)="cancel.emit()" aria-hidden="true"></div>
    <div class="confirm__container" role="dialog" aria-modal="true" aria-labelledby="confirm-title">
      <div class="confirm__header">
        <h2 id="confirm-title" class="confirm__title">{{ title() }}</h2>
      </div>
      <div class="confirm__body">
        <p class="confirm__message">{{ message() }}</p>
      </div>
      <div class="confirm__footer">
        <button
          app-button
          variant="outline"
          (click)="cancel.emit()"
        >
          Cancelar
        </button>
        <button
          app-button
          variant="danger"
          (click)="confirm.emit()"
        >
          {{ confirmLabel() }}
        </button>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        position: fixed;
        inset: 0;
        z-index: 115;
      }
      .confirm__backdrop {
        position: fixed;
        inset: 0;
        background: rgba(0, 0, 0, 0.5);
      }
      .confirm__container {
        position: fixed;
        top: 40vh;
        left: 50%;
        transform: translateX(-50%);
        width: min(420px, 90vw);
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
        box-shadow: var(--shadow-md);
        animation: confirmIn 0.25s ease;
      }
      .confirm__header {
        padding: var(--space-5);
        border-bottom: 1px solid var(--color-gray-100);
      }
      .confirm__title {
        margin: 0;
        font-size: var(--font-size-lg);
      }
      .confirm__body {
        padding: var(--space-5);
      }
      .confirm__message {
        margin: 0;
        color: var(--color-gray-700);
        font-size: var(--font-size-sm);
      }
      .confirm__footer {
        display: flex;
        justify-content: flex-end;
        gap: var(--space-3);
        padding: var(--space-4) var(--space-5);
        border-top: 1px solid var(--color-gray-100);
      }
      @keyframes confirmIn {
        from {
          opacity: 0;
          transform: translateX(-50%) translateY(12px);
        }
        to {
          opacity: 1;
          transform: translateX(-50%) translateY(0);
        }
      }
    `,
  ],
})
export class ConfirmDialogComponent {
  readonly title = input<string>('Confirmar ação');
  readonly message = input<string>('Tem certeza que deseja prosseguir?');
  readonly confirmLabel = input<string>('Confirmar');
  readonly confirm = output<void>();
  readonly cancel = output<void>();
}
