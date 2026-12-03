import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ToastService, Toast, ToastType } from '../../services/toast.service';

@Component({
  selector: 'app-toast',
  imports: [CommonModule],
  template: `
    <div class="toast-container" aria-label="notificações">
      @for (toast of toastService.toasts$(); track toast.id) {
        <div
          class="toast-item"
          [class]="toastClass(toast.type)"
          role="alert"
          aria-live="polite"
        >
          <div class="toast__icon" aria-hidden="true">{{ icon(toast.type) }}</div>
          <div class="toast__content">
            <div class="toast__title">{{ toast.title }}</div>
            <div *ngIf="toast.message" class="toast__message">{{ toast.message }}</div>
          </div>
          <button class="toast__close" (click)="toastService.remove(toast.id)" aria-label="Fechar">✕</button>
        </div>
      }
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        position: fixed;
        top: var(--space-6);
        right: var(--space-6);
        z-index: 120;
        flex-direction: column;
        gap: var(--space-3);
        pointer-events: none;
      }
      .toast-container {
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
        pointer-events: auto;
      }
      .toast-item {
        display: flex;
        align-items: center;
        gap: var(--space-3);
        padding: var(--space-4) var(--space-5);
        border-radius: var(--border-radius);
        box-shadow: var(--shadow-md);
        min-width: 300px;
        max-width: 420px;
        animation: toastIn 0.3s ease;
        pointer-events: auto;
      }
      .toast__icon {
        width: 1.5rem;
        height: 1.5rem;
        flex-shrink: 0;
      }
      .toast__content {
        flex: 1;
      }
      .toast__title {
        font-weight: var(--font-weight-semibold);
        font-size: var(--font-size-sm);
      }
      .toast__message {
        font-size: var(--font-size-xs);
        opacity: 0.9;
        margin-top: 0.125rem;
      }
      .toast__close {
        background: transparent;
        border: none;
        cursor: pointer;
        font-size: 1.25rem;
        padding: var(--space-1);
        line-height: 1;
        flex-shrink: 0;
      }
      .toast--success {
        background: var(--color-success-light);
        border: 1px solid var(--color-success);
        color: var(--color-success);
      }
      .toast--error {
        background: var(--color-error-light);
        border: 1px solid var(--color-error);
        color: var(--color-error);
      }
      .toast--warning {
        background: var(--color-warning-light);
        border: 1px solid var(--color-warning);
        color: var(--color-warning);
      }
      .toast--info {
        background: var(--color-info-light);
        border: 1px solid var(--color-info);
        color: var(--color-primary);
      }
      @keyframes toastIn {
        from {
          opacity: 0;
          transform: translateX(24px);
        }
        to {
          opacity: 1;
          transform: translateX(0);
        }
      }
    `,
  ],
})
export class ToastComponent {
  readonly toastService = inject(ToastService);

  protected toastClass(type: ToastType): string {
    return `toast-item toast--${type}`;
  }

  protected icon(type: ToastType): string {
    const icons: Record<ToastType, string> = {
      success: '✓',
      error: '!',
      warning: '⚠',
      info: 'i',
    };
    return icons[type];
  }
}
