import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FeaturePlaceholderComponent } from '../shared/feature-placeholder/feature-placeholder.component';

@Component({
  selector: 'app-fraudes',
  standalone: true,
  imports: [CommonModule, FeaturePlaceholderComponent],
  template: `
    <div class="feature-page">
      <app-feature-placeholder
        icon="⚠️"
        title="Detecção de Fraudes"
        description="Registros de possíveis indícios de fraude identificados nas receitas analisadas."
      />
    </div>
  `,
  styles: [
    `
      .feature-page {
        padding: 1.5rem;
        max-width: 800px;
        margin: 0 auto;
      }
    `,
  ],
})
export class FraudesPage {}
