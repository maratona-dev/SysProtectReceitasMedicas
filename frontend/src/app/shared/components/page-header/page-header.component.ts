import { CommonModule } from '@angular/common';
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-page-header',
  imports: [CommonModule],
  template: `
    <header class="page-header">
      <div class="page-header__content">
        <div class="page-header__title">
          <h1>{{ title() }}</h1>
          <p *ngIf="subtitle()" class="page-header__subtitle">{{ subtitle() }}</p>
        </div>
        <ng-content select="[actions]"></ng-content>
      </div>
    </header>
  `,
  styles: [
    `
      :host {
        display: block;
        border-bottom: 1px solid var(--color-gray-200);
        background: var(--color-white);
        margin-bottom: var(--space-6);
        padding: var(--space-4) 0;
        position: sticky;
        top: 0;
        z-index: 10;
      }
      .page-header__content {
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: var(--space-4);
      }
      .page-header__title h1 {
        margin: 0;
        font-size: var(--font-size-2xl);
      }
      .page-header__subtitle {
        margin: 0;
        color: var(--color-gray-500);
        font-size: var(--font-size-sm);
      }
    `,
  ],
})
export class PageHeaderComponent {
  readonly title = input<string>('');
  readonly subtitle = input<string>('');
}
