import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { UserRole } from '../../core/models/user.model';

@Component({
  selector: 'app-header',
  imports: [CommonModule, RouterLink],
  template: `
    <header class="app-header">
      <div class="app-header__brand">
        <a routerLink="/dashboard" class="brand__link">
          <span class="brand__mark">SP</span>
          <span class="brand__name">SysProtect</span>
          <span class="brand__subtitle">Receitas Médicas</span>
        </a>
      </div>

      <div class="app-header__spacer"></div>

      <div class="app-header__user" *ngIf="authService.isAuthenticated(); else anonymous">
        <div class="user__info">
          <div class="user__name">{{ userFullName() }}</div>
          <div class="user__role">{{ userRole() }}</div>
        </div>
        <button app-button variant="ghost" size="sm" (click)="logout()">
          Sair
        </button>
      </div>

      <ng-template #anonymous>
        <a routerLink="/login" app-button variant="outline">Entrar</a>
      </ng-template>
    </header>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .app-header {
        height: var(--header-height, 64px);
        background: var(--color-white);
        border-bottom: 1px solid var(--color-gray-200);
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 0 var(--space-6);
        position: sticky;
        top: 0;
        z-index: var(--header-z, 50);
      }
      .app-header__spacer {
        flex: 1;
      }
      .brand__link {
        display: flex;
        align-items: center;
        gap: var(--space-2);
        text-decoration: none;
        color: var(--color-primary);
      }
      .brand__mark {
        width: 32px;
        height: 32px;
        background: var(--color-primary);
        color: var(--color-white);
        border-radius: var(--border-radius-sm);
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: var(--font-weight-bold);
        font-size: 1.125rem;
      }
      .brand__name {
        font-weight: var(--font-weight-bold);
        font-size: var(--font-size-lg);
      }
      .brand__subtitle {
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
      }
      .app-header__user {
        display: flex;
        align-items: center;
        gap: var(--space-3);
      }
      .user__info {
        display: flex;
        flex-direction: column;
      }
      .user__name {
        font-weight: var(--font-weight-semibold);
        font-size: var(--font-size-sm);
        color: var(--color-gray-800);
      }
      .user__role {
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
        text-transform: uppercase;
        letter-spacing: 0.05em;
      }
    `,
  ],
})
export class HeaderComponent {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected userFullName(): string {
    const user = this.authService.getCurrentUser();
    return user ? user.fullName : 'Usuário';
  }

  protected userRole(): string {
    const user = this.authService.getCurrentUser();
    if (!user) return '';
    const roles = user.roles.map((r: UserRole) => r.name).join(', ');
    return roles || '—';
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
