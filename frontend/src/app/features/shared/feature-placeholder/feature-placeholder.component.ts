import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-feature-placeholder',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="feature-placeholder">
      <div class="feature-placeholder-icon">{{ icon() }}</div>
      <h2 class="feature-placeholder-title">{{ title() }}</h2>
      <p class="feature-placeholder-description">{{ description() }}</p>
      <div class="feature-placeholder-note">
        <strong>Em desenvolvimento:</strong> esta página é um placeholder da
        arquitetura inicial. A integração com o backend será implementada nas
        próximas etapas.
      </div>
      <ng-content />
    </div>
  `,
  styleUrl: './feature-placeholder.component.css',
})
export class FeaturePlaceholderComponent {
  readonly icon = input('📄');
  readonly title = input('Funcionalidade');
  readonly description = input(
    'Esta página ainda não foi implementada na etapa atual.'
  );
}
