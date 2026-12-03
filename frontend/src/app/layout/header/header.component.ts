import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { UserRole } from '../../core/models/user.model';
import { UnitContextService } from '../../core/services/unit-context.service';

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
        <label *ngIf="unitContext.units().length" class="unit-selector">
          <span>Unidade gestora</span>
          <select
            aria-label="Unidade gestora autorizada"
            [value]="unitContext.selectedUnitId()"
            (change)="selectUnit($event)"
          >
            <option *ngFor="let unit of unitContext.units()" [value]="unit.id">
              {{ unit.label }}<ng-container *ngIf="unit.detail"> · {{ unit.detail }}</ng-container>
            </option>
          </select>
        </label>
        <span *ngIf="unitContext.loading()" class="unit-selector__status" role="status">
          Carregando unidades…
        </span>
        <span *ngIf="unitContext.error()" class="unit-selector__error" role="status">
          {{ unitContext.error() }}
        </span>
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
      .unit-selector {
        display: grid;
        gap: 0.125rem;
        min-width: 13rem;
        max-width: 20rem;
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
      }
      .unit-selector select {
        max-width: 100%;
        border: 1px solid var(--color-gray-300);
        border-radius: var(--border-radius-sm);
        padding: 0.25rem 0.5rem;
        color: var(--color-gray-800);
        background: var(--color-white);
      }
      .unit-selector__status,
      .unit-selector__error {
        font-size: var(--font-size-xs);
      }
      .unit-selector__error { color: var(--color-danger, #b91c1c); }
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
export class HeaderComponent implements OnInit {
  readonly authService = inject(AuthService);
  readonly unitContext = inject(UnitContextService);
  private readonly router = inject(Router);

  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      this.unitContext.load();
    }
  }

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
    this.unitContext.clear();
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  selectUnit(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.unitContext.select(select.value);
  }
}
