import { Component, input, output } from '@angular/core';
import { ButtonComponent } from '../button/button.component';

@Component({
  selector: 'app-modal',
  imports: [ButtonComponent],
  template: `
    @if (open()) {
      <div class="modal__backdrop" (click)="close.emit()" aria-hidden="true"></div>
      <div
        class="modal__container"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
      >
        <div class="modal__header">
          <h2 id="modal-title" class="modal__title">{{ title() }}</h2>
          <button
            app-button
            variant="ghost"
            size="sm"
            class="modal__close"
            (click)="close.emit()"
            aria-label="Fechar"
          >
            ✕
          </button>
        </div>
        <div class="modal__body">
          <ng-content select="[modal-body]"></ng-content>
        </div>
        <div class="modal__footer">
          <ng-content select="[modal-footer]"></ng-content>
        </div>
      </div>
    }
  `,
  styles: [
    `
      :host {
        display: block;
        position: fixed;
        inset: 0;
        z-index: 110;
      }
      .modal__backdrop {
        position: fixed;
        inset: 0;
        background: rgba(0, 0, 0, 0.45);
        backdrop-filter: blur(2px);
      }
      .modal__container {
        position: fixed;
        top: 12vh;
        left: 50%;
        transform: translateX(-50%);
        width: min(560px, 92vw);
        max-height: 78vh;
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
        box-shadow: var(--shadow-md);
        display: flex;
        flex-direction: column;
        animation: modalIn 0.25s ease;
      }
      .modal__header {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: var(--space-5);
        border-bottom: 1px solid var(--color-gray-100);
      }
      .modal__title {
        margin: 0;
        font-size: var(--font-size-lg);
      }
      .modal__body {
        padding: var(--space-5);
        overflow-y: auto;
      }
      .modal__footer {
        display: flex;
        justify-content: flex-end;
        gap: var(--space-3);
        padding: var(--space-4) var(--space-5);
        border-top: 1px solid var(--color-gray-100);
      }
      .modal__close {
        padding: var(--space-1);
      }
      @keyframes modalIn {
        from {
          opacity: 0;
          transform: translateX(-50%) translateY(-12px);
        }
        to {
          opacity: 1;
          transform: translateX(-50%) translateY(0);
        }
      }
    `,
  ],
})
export class ModalComponent {
  readonly open = input<boolean>(false);
  readonly title = input<string>('');
  readonly close = output<void>();
}
