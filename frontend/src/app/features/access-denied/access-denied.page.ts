import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ButtonComponent } from '../../shared/components/button/button.component';

@Component({
  selector: 'app-access-denied',
  standalone: true,
  imports: [CommonModule, RouterLink, ButtonComponent],
  template: `
    <div class="error-page">
      <div class="error-card">
        <div class="error-icon">🔒</div>
        <h1 class="error-title">Acesso Negado</h1>
        <p class="error-description">
          Você não possui permissão para acessar esta página.
        </p>
        <div class="error-actions">
          <button app-button variant="primary" [routerLink]="['/dashboard']">
            Voltar ao Dashboard
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrl: './access-denied.page.css',
})
export class AccessDeniedPage {}
