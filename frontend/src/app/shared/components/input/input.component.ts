import { CommonModule } from '@angular/common';
import {
  Component,
  input,
  model,
  forwardRef,
  Inject,
  ElementRef,
  afterNextRender,
  inject,
} from '@angular/core';
import { NG_VALUE_ACCESSOR, ControlValueAccessor } from '@angular/forms';

@Component({
  selector: 'app-input',
  imports: [CommonModule],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => InputComponent),
      multi: true,
    },
  ],
  template: `
    <div class="field" [class.field--error]="error()">
      <label *ngIf="label()" class="label">{{ label() }}</label>
      <input
        #inputEl
        [type]="type()"
        class="input"
        [id]="id()"
        [placeholder]="placeholder()"
        [disabled]="disabled()"
        [required]="required()"
        [value]="value()"
        (input)="onInput($event)"
        (blur)="onTouched()"
        [class.input--error]="error()"
      />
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
export class InputComponent implements ControlValueAccessor {
  readonly id = input<string>('');
  readonly label = input<string>('');
  readonly placeholder = input<string>('');
  readonly type = input<
    'text' | 'email' | 'password' | 'number' | 'date' | 'datetime-local'
  >('text');
  readonly disabled = input<boolean>(false);
  readonly required = input<boolean>(false);
  readonly error = input<string>('');
  readonly value = model<string>('');

  private readonly inputEl = inject(ElementRef<HTMLInputElement>);
  private onChange = (value: string) => {};
  private onTouched = () => {};

  constructor() {
    afterNextRender(() => {
      this.writeValue(this.value());
    });
  }

  onInput(event: Event): void {
    const target = event.target as HTMLInputElement;
    this.value.set(target.value);
    this.onChange(target.value);
  }

  writeValue(value: string): void {
    this.value.set(value ?? '');
    const el = this.inputEl.nativeElement;
    if (el) {
      el.value = value ?? '';
    }
  }

  registerOnChange(fn: (value: string) => void): void {
    this.onChange = fn;
  }

  registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  setDisabledState(_isDisabled: boolean): void {
    // O input desabilitado é controlado via input() disabled(); não há efeito colateral aqui.
  }
}
