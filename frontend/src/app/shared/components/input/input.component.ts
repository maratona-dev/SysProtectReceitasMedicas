import { Component, input, model } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

export type InputType = 'text' | 'password' | 'email' | 'number' | 'tel';

@Component({
  selector: 'app-input',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="sp-input-wrapper">
      @if (label()) {
        <label class="sp-input-label" [for]="id()">{{ label() }}</label>
      }
      <input
        [id]="id()"
        [type]="type()"
        [class.sp-input]="true"
        [class.sp-input-error]="error()"
        [placeholder]="placeholder()"
        [disabled]="disabled()"
        [ngModel]="value()"
        (blur)="onBlur()"
        autocomplete="off"
      />
      @if (error()) {
        <span class="sp-input-error-text">{{ error() }}</span>
      }
    </div>
  `,
  styleUrl: './input.component.css',
})
export class InputComponent {
  readonly id = input<string>('');
  readonly label = input<string>('');
  readonly placeholder = input<string>('');
  readonly type = input<InputType>('text');
  readonly disabled = input(false);
  readonly error = input<string>('');

  readonly value = model<string>('');

  private _touched = false;

  onBlur(): void {
    this._touched = true;
  }

  get showError(): boolean {
    return this._touched && !!this.error();
  }
}
