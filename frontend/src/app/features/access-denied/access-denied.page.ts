import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ButtonComponent } from '../../shared/components/button/button.component';

@Component({
  selector: 'app-access-denied',
  imports: [RouterLink, ButtonComponent],
  template: `
    <div class="access-denied">
      <div class="access-denied__card">
        <div class="access-denied__code">403</div>
        <h1 class="access-denied__title">Acesso negado</h1>
        <p class="access-denied__message">
          Você não possui permissão para acessar este recurso. Esta área é
          restrita ao perfil <strong>ADMIN</strong>.
        </p>
        <p class="access-denied__hint">
          Se você precisa acessar esta página, faça login como administrador.
        </p>
        <div class="access-denied__actions">
          <button app-button variant="outline" routerLink="/dashboard">
            Voltar ao painel
          </button>
          <button app-button variant="outline" routerLink="/login">
            Fazer login novamente
          </button>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .access-denied {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 60vh;
        padding: var(--space-6);
      }
      .access-denied__card {
        text-align: center;
        max-width: 420px;
      }
      .access-denied__code {
        font-size: 6rem;
        font-weight: var(--font-weight-bold);
        color: var(--color-gray-200);
        line-height: 1;
      }
      .access-denied__title {
        font-size: var(--font-size-2xl);
        margin: var(--space-3) 0 var(--space-2) 0;
        color: var(--color-primary);
      }
      .access-denied__message {
        margin: 0 0 var(--space-4) 0;
        color: var(--color-gray-500);
        font-size: var(--font-size-sm);
      }
      .access-denied__hint {
        margin: 0 0 var(--space-6) 0;
        color: var(--color-gray-600);
        font-size: var(--font-size-xs);
        font-style: italic;
      }
      .access-denied__actions {
        display: flex;
        gap: var(--space-3);
        justify-content: center;
      }
    `,
  ],
})
export class AccessDeniedPageComponent {}
