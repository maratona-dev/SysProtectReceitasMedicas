import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ButtonComponent } from '../../shared/components/button/button.component';

@Component({
  selector: 'app-not-found',
  standalone: true,
  imports: [CommonModule, RouterLink, ButtonComponent],
  template: `
    <div class="error-page">
      <div class="error-card">
        <div class="error-code">404</div>
        <div class="error-icon">🔎</div>
        <h1 class="error-title">Página não encontrada</h1>
        <p class="error-description">
          A página que você está procurando não existe ou foi movida.
        </p>
        <div class="error-actions">
          <button app-button variant="primary" [routerLink]="['/dashboard']">
            Voltar ao Dashboard
          </button>
        </div>
      </div>
    </div>
  `,
  styleUrl: './not-found.page.css',
})
export class NotFoundPage {}
