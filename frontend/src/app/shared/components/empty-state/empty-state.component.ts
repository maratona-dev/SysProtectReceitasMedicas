import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-empty-state',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="empty-state">
      <div class="empty-icon">{{ icon() }}</div>
      <h3 class="empty-title">{{ title() }}</h3>
      <p class="empty-description">{{ description() }}</p>
      <ng-content select="[appEmptyAction]" />
    </div>
  `,
  styleUrl: './empty-state.component.css',
})
export class EmptyStateComponent {
  readonly icon = input('📭');
  readonly title = input('Sem dados disponíveis');
  readonly description = input('Não há registros para exibir no momento.');
}
