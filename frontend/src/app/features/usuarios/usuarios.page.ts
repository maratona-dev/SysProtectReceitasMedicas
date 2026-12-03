import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FeaturePlaceholderComponent } from '../shared/feature-placeholder/feature-placeholder.component';

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, FeaturePlaceholderComponent],
  template: `
    <div class="feature-page">
      <app-feature-placeholder
        icon="🛡️"
        title="Gerenciamento de Usuários"
        description="Cadastro, edição e controle de perfis de acesso (ADMIN / USER) dos usuários do sistema."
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
export class UsuariosPage {}
