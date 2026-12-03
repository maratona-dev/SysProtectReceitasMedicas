import { CommonModule } from '@angular/common';
import { Component, input, output } from '@angular/core';

export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger';
export type ButtonSize = 'sm' | 'base' | 'lg';

@Component({
  selector: 'app-button',
  imports: [CommonModule],
  template: `
    <button
      [type]="type()"
      [class]="btnClass()"
      [class.btn--block]="block()"
      [disabled]="disabled()"
      (click)="clicked.emit($event)"
    >
      <span *ngIf="icon()" class="btn__icon">{{ icon() }}</span>
      <span class="btn__label"><ng-content /></span>
    </button>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .btn__icon {
        display: inline-flex;
        align-items: center;
        font-size: 1rem;
      }
    `,
  ],
})
export class ButtonComponent {
  readonly variant = input<ButtonVariant>('primary');
  readonly size = input<ButtonSize>('base');
  readonly type = input<'button' | 'submit' | 'reset'>('button');
  readonly disabled = input<boolean>(false);
  readonly block = input<boolean>(false);
  readonly icon = input<string>('');
  readonly clicked = output<MouseEvent>();

  protected btnClass(): string {
    const variants: Record<ButtonVariant, string> = {
      primary: 'btn',
      secondary: 'btn--secondary',
      outline: 'btn--outline',
      ghost: 'btn--ghost',
      danger: 'btn--danger',
    };
    const sizes: Record<ButtonSize, string> = {
      sm: 'btn--sm',
      base: '',
      lg: 'btn--lg',
    };
    return `btn ${variants[this.variant()]} ${sizes[this.size()]}`.trim();
  }
}
