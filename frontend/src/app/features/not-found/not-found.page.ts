import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ButtonComponent } from '../../shared/components/button/button.component';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink, ButtonComponent],
  template: `
    <div class="not-found">
      <div class="not-found__card">
        <div class="not-found__code">404</div>
        <h1 class="not-found__title">Página não encontrada</h1>
        <p class="not-found__message">
          O endereço acessado não existe ou não está disponível.
        </p>
        <button app-button variant="primary" routerLink="/dashboard">
          Voltar ao painel
        </button>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .not-found {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 60vh;
        padding: var(--space-6);
      }
      .not-found__card {
        text-align: center;
        max-width: 420px;
      }
      .not-found__code {
        font-size: 6rem;
        font-weight: var(--font-weight-bold);
        color: var(--color-gray-200);
        line-height: 1;
      }
      .not-found__title {
        font-size: var(--font-size-2xl);
        margin: var(--space-3) 0 var(--space-2) 0;
        color: var(--color-primary);
      }
      .not-found__message {
        margin: 0 0 var(--space-6) 0;
        color: var(--color-gray-500);
        font-size: var(--font-size-sm);
      }
    `,
  ],
})
export class NotFoundPageComponent {}
