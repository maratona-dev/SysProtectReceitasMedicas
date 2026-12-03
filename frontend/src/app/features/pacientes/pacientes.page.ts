import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FeaturePlaceholderComponent } from '../shared/feature-placeholder/feature-placeholder.component';

@Component({
  selector: 'app-pacientes',
  standalone: true,
  imports: [CommonModule, FeaturePlaceholderComponent],
  template: `
    <div class="feature-page">
      <app-feature-placeholder
        icon="👥"
        title="Gestão de Pacientes"
        description="Consulta e cadastro de pacientes cujas receitas médicas serão analisadas pelo sistema."
      >
        <div class="feature-actions">
          <button app-button variant="primary" class="feature-action-btn">
            Novo Paciente
          </button>
        </div>
      </app-feature-placeholder>
    </div>
  `,
  styles: [
    `
      .feature-page {
        padding: 1.5rem;
        max-width: 800px;
        margin: 0 auto;
      }
      .feature-actions {
        margin-top: 1.5rem;
        display: flex;
        gap: 0.5rem;
        justify-content: flex-end;
      }
      .feature-action-btn {
        width: auto;
      }
    `,
  ],
})
export class PacientesPage {}
