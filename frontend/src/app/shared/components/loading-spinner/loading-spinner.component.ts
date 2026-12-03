import { Component, input } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  imports: [],
  template: `<div class="spinner" [attr.aria-label]="label()" aria-hidden="true"></div>`,
  styles: [],
})
export class LoadingSpinnerComponent {
  readonly label = input<string>('Carregando...');
}
