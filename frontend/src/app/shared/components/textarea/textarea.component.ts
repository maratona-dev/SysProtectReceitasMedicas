import { CommonModule } from '@angular/common';
import { Component, input, model } from '@angular/core';

@Component({
  selector: 'app-textarea',
  imports: [CommonModule],
  template: `
    <div class="field" [class.field--error]="error()">
      <label *ngIf="label()" class="label">{{ label() }}</label>
      <textarea
        class="input sp-input"
        [id]="id()"
        [placeholder]="placeholder()"
        [disabled]="disabled()"
        [required]="required()"
        [rows]="rows()"
        [value]="value()"
        (input)="value.set($any($event.target).value)"
        [class.input--error]="error()"
      ></textarea>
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
      .input--error {
        border-color: #b91c1c;
      }
    `,
  ],
})
export class TextareaComponent {
  readonly id = input<string>('');
  readonly label = input<string>('');
  readonly placeholder = input<string>('');
  readonly disabled = input<boolean>(false);
  readonly required = input<boolean>(false);
  readonly rows = input<number>(4);
  readonly error = input<string>('');
  readonly value = model<string>('');
}
