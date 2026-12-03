import { Component, input } from '@angular/core';

export type BadgeVariant = 'default' | 'success' | 'warning' | 'error' | 'info';

@Component({
  selector: 'app-badge',
  imports: [],
  template: `<span class="badge" [class]="badgeClass()"><ng-content /></span>`,
  styles: [
    `
      :host {
        display: inline-block;
      }
    `,
  ],
})
export class BadgeComponent {
  readonly variant = input<BadgeVariant>('default');

  protected badgeClass(): string {
    const variants: Record<BadgeVariant, string> = {
      default: 'badge',
      success: 'badge--success',
      warning: 'badge--warning',
      error: 'badge--error',
      info: 'badge--info',
    };
    return variants[this.variant()];
  }
}
