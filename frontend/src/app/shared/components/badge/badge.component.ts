import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';

export type StatusVariant =
  | 'default'
  | 'success'
  | 'warning'
  | 'danger'
  | 'info';

@Component({
  selector: 'app-badge',
  standalone: true,
  imports: [CommonModule],
  template: `
    <span class="sp-badge" [class]="variantClass()">{{ label() }}</span>
  `,
  styleUrl: './badge.component.css',
})
export class BadgeComponent {
  readonly label = input('');
  readonly variant = input<StatusVariant>('default');

  readonly variantClass = () => {
    const base =
      'sp-badge inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium';
    const variants: Record<StatusVariant, string> = {
      default: 'bg-slate-100 text-slate-700',
      success: 'bg-green-100 text-green-800',
      warning: 'bg-amber-100 text-amber-800',
      danger: 'bg-red-100 text-red-800',
      info: 'bg-blue-100 text-blue-800',
    };
    return `${base} ${variants[this.variant()]}`;
  };
}
