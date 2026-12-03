import { Component, input, output } from '@angular/core';
import { CommonModule } from '@angular/common';

export type ButtonVariant = 'primary' | 'secondary' | 'danger' | 'ghost';
export type ButtonSize = 'sm' | 'md' | 'lg';

@Component({
  selector: 'app-button',
  standalone: true,
  imports: [CommonModule],
  template: `
    <button
      type="button"
      [class]="buttonClasses()"
      [disabled]="disabled()"
      (click)="clicked.emit()"
    >
      <ng-content />
    </button>
  `,
  styleUrl: './button.component.css',
})
export class ButtonComponent {
  readonly variant = input<ButtonVariant>('primary');
  readonly size = input<ButtonSize>('md');
  readonly disabled = input(false);
  readonly clicked = output<void>();

  readonly buttonClasses = () => {
    const base =
      'sp-btn inline-flex items-center justify-center gap-2 rounded-md font-medium transition-colors focus:outline-none focus:ring-2 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed';
    const variants: Record<ButtonVariant, string> = {
      primary:
        'bg-navy-800 text-white focus:ring-navy-500 hover:bg-navy-700',
      secondary:
        'bg-slate-100 text-slate-900 focus:ring-slate-400 hover:bg-slate-200',
      danger:
        'bg-red-600 text-white focus:ring-red-500 hover:bg-red-700',
      ghost:
        'bg-transparent text-slate-600 focus:ring-slate-300 hover:bg-slate-100',
    };
    const sizes: Record<ButtonSize, string> = {
      sm: 'px-3 py-1.5 text-sm',
      md: 'px-4 py-2 text-sm',
      lg: 'px-6 py-2.5 text-base',
    };
    return `${base} ${variants[this.variant()]} ${sizes[this.size()]}`;
  };
}
