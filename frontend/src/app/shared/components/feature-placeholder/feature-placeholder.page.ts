import { Component, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ButtonComponent } from '../button/button.component';

export interface PlaceholderData {
  title: string;
  subtitle: string;
  status: 'SEM_ENDPOINT' | 'PARCIAL' | 'DISPONIVEL';
  detail: string;
}

@Component({
  selector: 'app-feature-placeholder',
  imports: [RouterLink, ButtonComponent],
  template: `
    <div class="placeholder">
      <div class="placeholder__card">
        <div class="placeholder__badge">{{ statusLabel(data().status) }}</div>
        <h1 class="placeholder__title">{{ data().title }}</h1>
        <p class="placeholder__subtitle">{{ data().subtitle }}</p>

        <div class="placeholder__detail">
          <h3>Status da integração</h3>
          <p>{{ data().detail }}</p>

          <p class="placeholder__note">
            <strong>Observação:</strong> esta funcionalidade está com a estrutura de frontend
            preparada (rota, componente e service aguardando), mas o backend ainda não expõe o
            endpoint HTTP correspondente. Nenhum dado fictício é apresentado como real.
          </p>
        </div>

        <div class="placeholder__actions">
          <button app-button variant="outline" routerLink="/dashboard">Voltar ao dashboard</button>
        </div>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .placeholder {
        display: flex;
        align-items: center;
        justify-content: center;
        min-height: 60vh;
        padding: var(--space-6);
      }
      .placeholder__card {
        width: 100%;
        max-width: 640px;
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
        padding: var(--space-8);
        box-shadow: var(--shadow-sm);
      }
      .placeholder__badge {
        display: inline-flex;
        align-items: center;
        gap: var(--space-2);
        padding: 0.25em 0.75em;
        font-size: var(--font-size-xs);
        font-weight: var(--font-weight-semibold);
        border-radius: 999px;
        margin-bottom: var(--space-4);
      }
      .badge--sem-endpoint {
        background: #fef2f2;
        color: #b91c1c;
        border: 1px solid #fecaca;
      }
      .badge--parcial {
        background: #fdf3e3;
        color: #b45309;
        border: 1px solid #fdba74;
      }
      .badge--disponivel {
        background: #e9f7ef;
        color: #1e7a46;
        border: 1px solid #a7d3a7;
      }
      .placeholder__title {
        font-size: var(--font-size-3xl);
        margin: 0 0 var(--space-2) 0;
        color: var(--color-primary);
      }
      .placeholder__subtitle {
        margin: 0 0 var(--space-6) 0;
        color: var(--color-gray-500);
        font-size: var(--font-size-sm);
      }
      .placeholder__detail {
        border-top: 1px solid var(--color-gray-100);
        padding-top: var(--space-6);
      }
      .placeholder__detail h3 {
        margin: 0 0 var(--space-2) 0;
        font-size: var(--font-size-sm);
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--color-gray-500);
      }
      .placeholder__detail p {
        margin: 0 0 var(--space-4) 0;
        color: var(--color-gray-700);
        line-height: var(--line-height-relaxed);
      }
      .placeholder__note {
        margin: 0;
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
      }
      .placeholder__actions {
        margin-top: var(--space-6);
        display: flex;
        gap: var(--space-3);
        justify-content: flex-start;
      }
    `,
  ],
})
export class FeaturePlaceholderPageComponent {
  private readonly route = inject(ActivatedRoute);

  protected data(): PlaceholderData {
    return (this.route.snapshot.data as PlaceholderData) ?? {
      title: 'Funcionalidade',
      subtitle: '',
      status: 'SEM_ENDPOINT',
      detail: 'Sem informações de contrato.',
    };
  }

  protected statusLabel(status: PlaceholderData['status']): string {
    const labels = {
      SEM_ENDPOINT: 'Sem endpoint backend',
      PARCIAL: 'Parcialmente implementado',
      DISPONIVEL: 'Disponível',
    };
    return labels[status];
  }

  protected statusClass(status: PlaceholderData['status']): string {
    return {
      SEM_ENDPOINT: 'badge--sem-endpoint',
      PARCIAL: 'badge--parcial',
      DISPONIVEL: 'badge--disponivel',
    }[status];
  }
}
