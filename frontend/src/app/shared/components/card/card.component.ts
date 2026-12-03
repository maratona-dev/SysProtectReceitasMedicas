import { CommonModule } from '@angular/common';
import { Component, input } from '@angular/core';

@Component({
  selector: 'app-card',
  imports: [CommonModule],
  template: `
    <div class="card" [class.card--padded]="padded()">
      <div class="card-header" *ngIf="header() || headerContent">
        <ng-content select="[card-header]"></ng-content>
        <span *ngIf="!headerContent">{{ header() }}</span>
      </div>
      <div class="card-body">
        <ng-content select="[card-body], :not([card-header])"></ng-content>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .card--padded {
        padding: var(--space-6, 1.5rem);
      }
    `,
  ],
})
export class CardComponent {
  readonly padded = input<boolean>(true);
  readonly header = input<string>('');
  protected headerContent = false;
}
