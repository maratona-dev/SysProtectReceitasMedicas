import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FeaturePlaceholderComponent } from '../shared/feature-placeholder/feature-placeholder.component';

@Component({
  selector: 'app-regras',
  standalone: true,
  imports: [CommonModule, FeaturePlaceholderComponent],
  template: `
    <div class="feature-page">
      <app-feature-placeholder
        icon="📏"
        title="Regras de Validação"
        description="Configuração das regras de negócio utilizadas na validação automatizada de receitas."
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
export class RegrasPage {}
