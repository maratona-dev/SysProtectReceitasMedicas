import { CommonModule } from '@angular/common';
import { Component, input, model } from '@angular/core';

export interface SelectOption {
  value: string | number;
  label: string;
  disabled?: boolean;
}

@Component({
  selector: 'app-select',
  imports: [CommonModule],
  template: `
    <div class="field" [class.field--error]="error()">
      <label *ngIf="label()" class="label">{{ label() }}</label>
      <select
        class="select"
        [id]="id()"
        [attr.placeholder]="placeholder() || undefined"
        [disabled]="disabled()"
        [required]="required()"
        [value]="value()"
        (change)="value.set($any($event.target).value)"
        [class.select--error]="error()"
      >
        <option *ngIf="placeholder()" [value]="" disabled>{{ placeholder() }}</option>
        <option *ngFor="let opt of options()" [value]="opt.value" [disabled]="opt.disabled">
          {{ opt.label }}
        </option>
      </select>
      <span *ngIf="error()" class="helper-text text--error">{{ error() }}</span>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .text--error {
        color: #b91c1c;
        font-size: 0.875rem;
      }
      .select--error {
        border-color: #b91c1c;
      }
    `,
  ],
})
export class SelectComponent {
  readonly id = input<string>('');
  readonly label = input<string>('');
  readonly placeholder = input<string>('');
  readonly options = input<SelectOption[]>([]);
  readonly disabled = input<boolean>(false);
  readonly required = input<boolean>(false);
  readonly error = input<string>('');
  readonly value = model<string | number>('');
}
