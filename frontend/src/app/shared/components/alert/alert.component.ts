import { Component, input, output } from '@angular/core';

export type AlertVariant = 'error' | 'success' | 'warning' | 'info';

@Component({
  selector: 'app-alert',
  imports: [],
  template: `
    <div class="alert" [class]="alertClass()" role="alert">
      <span class="alert__icon" aria-hidden="true">{{ icon() }}</span>
      <span class="alert__message"><ng-content /></span>
    </div>
  `,
  styles: [],
})
export class AlertComponent {
  readonly variant = input<AlertVariant>('info');
  readonly closable = input<boolean>(false);
  readonly closed = output<void>();

  protected alertClass(): string {
    const variants: Record<AlertVariant, string> = {
      error: 'alert--error',
      success: 'alert--success',
      warning: 'alert--warning',
      info: 'alert--info',
    };
    return `alert ${variants[this.variant()]}`.trim();
  }

  protected icon(): string {
    const icons: Record<AlertVariant, string> = {
      error: '!',
      success: '✓',
      warning: '⚠',
      info: 'i',
    };
    return icons[this.variant()];
  }

  close(): void {
    this.closed.emit();
  }
}
