import { CommonModule } from '@angular/common';
import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

export interface BreadcrumbItem {
  label: string;
  url?: string;
}

@Component({
  selector: 'app-breadcrumb',
  imports: [CommonModule, RouterLink],
  template: `
    <nav class="breadcrumb" aria-label="navegação">
      <ol class="breadcrumb__list">
        @for (item of items(); track item.label; let last = $last) {
          <li class="breadcrumb__item">
            <a *ngIf="!last && item.url" [routerLink]="item.url">{{ item.label }}</a>
            <span *ngIf="last || !item.url">{{ item.label }}</span>
            <span *ngIf="!last" class="breadcrumb__separator" aria-hidden="true">›</span>
          </li>
        }
      </ol>
    </nav>
  `,
  styles: [
    `
      :host {
        display: block;
        margin-bottom: var(--space-4);
      }
      .breadcrumb__list {
        display: flex;
        align-items: center;
        gap: var(--space-2);
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
        padding: var(--space-2) 0;
      }
      .breadcrumb__item a {
        color: var(--color-primary);
        text-decoration: none;
      }
      .breadcrumb__item a:hover {
        text-decoration: underline;
      }
      .breadcrumb__separator {
        color: var(--color-gray-400);
      }
    `,
  ],
})
export class BreadcrumbComponent {
  readonly items = input<BreadcrumbItem[]>([]);
}
