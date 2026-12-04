import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { ButtonComponent } from '../../shared/components/button/button.component';

export interface SidebarItem {
  label: string;
  icon: string;
  url: string;
  role?: string;
  badge?: string;
}

@Component({
  selector: 'app-sidebar',
  imports: [CommonModule, RouterLink, RouterLinkActive, ButtonComponent],
  template: `
    <aside class="app-sidebar" [class.sidebar--collapsed]="collapsed()">
      <div class="sidebar__brand">
        <a routerLink="/dashboard" class="brand__link">
          <span class="brand__mark">SP</span>
          <span *ngIf="!collapsed()" class="brand__name">SysProtect</span>
        </a>
        <button
          class="sidebar__toggle"
          (click)="toggle()"
          aria-label="Alternar sidebar"
        >
          {{ collapsed() ? '☰' : '✕' }}
        </button>
      </div>

      <nav class="sidebar__nav" aria-label="navegação principal">
        @for (item of visibleItems(); track item.url) {
          <a
            [routerLink]="item.url"
            routerLinkActive="nav__item--active"
            [class.nav__item]="true"
            class="nav__item"
          >
            <span class="nav__icon" aria-hidden="true">{{ item.icon }}</span>
            <span class="nav__label" *ngIf="!collapsed()">{{ item.label }}</span>
            <span *ngIf="item.badge" class="nav__badge">{{ item.badge }}</span>
          </a>
        }
      </nav>

      <div class="sidebar__footer">
        <button app-button variant="ghost" size="sm" class="logout-btn" (click)="logout()">
          Sair
        </button>
      </div>
    </aside>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .app-sidebar {
        position: fixed;
        inset: 0;
        width: var(--sidebar-width, 260px);
        background: var(--color-primary);
        color: var(--color-white);
        z-index: var(--sidebar-z, 40);
        display: flex;
        flex-direction: column;
        transition: var(--transition, $transition);
      }
      .app-sidebar.sidebar--collapsed {
        width: var(--sidebar-collapsed-width, 72px);
      }
      .sidebar__brand {
        height: var(--header-height, 64px);
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 0 var(--space-4);
        border-bottom: 1px solid rgba(255, 255, 255, 0.1);
      }
      .brand__link {
        display: flex;
        align-items: center;
        gap: var(--space-2);
        text-decoration: none;
        color: var(--color-white);
      }
      .brand__mark {
        width: 32px;
        height: 32px;
        background: rgba(255, 255, 255, 0.15);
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
        white-space: nowrap;
        opacity: 1;
        transition: opacity 0.2s;
      }
      .sidebar--collapsed .brand__name {
        opacity: 0;
        width: 0;
        overflow: hidden;
      }
      .sidebar__toggle {
        background: transparent;
        border: none;
        color: var(--color-white);
        cursor: pointer;
        font-size: 1.25rem;
        padding: var(--space-1);
      }
      .sidebar__nav {
        flex: 1;
        overflow-y: auto;
        padding: var(--space-3) 0;
      }
      .nav__item {
        display: flex;
        align-items: center;
        gap: var(--space-3);
        padding: var(--space-3) var(--space-4);
        color: rgba(255, 255, 255, 0.75);
        text-decoration: none;
        font-size: var(--font-size-sm);
        font-weight: var(--font-weight-medium);
        border-left: 3px solid transparent;
        transition: var(--transition-fast);
        white-space: nowrap;
      }
      .nav__item:hover,
      .nav__item--active {
        color: var(--color-white);
        background: rgba(255, 255, 255, 0.1);
        border-left-color: var(--color-primary-light);
      }
      .nav__icon {
        width: 20px;
        text-align: center;
        flex-shrink: 0;
      }
      .nav__label {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        opacity: 1;
        transition: opacity 0.2s;
      }
      .sidebar--collapsed .nav__label {
        opacity: 0;
        width: 0;
        overflow: hidden;
      }
      .nav__badge {
        margin-left: auto;
        font-size: 0.6875rem;
        padding: 0.125em 0.5em;
        background: rgba(255, 255, 255, 0.15);
        border-radius: 999px;
      }
      .sidebar__footer {
        padding: var(--space-3) var(--space-4);
        border-top: 1px solid rgba(255, 255, 255, 0.1);
      }
      .sidebar--collapsed .logout-btn .btn__label {
        display: none;
      }
    `,
  ],
})
export class SidebarComponent {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly collapsed = signal(false);

  readonly items: SidebarItem[] = [
    { label: 'Dashboard', icon: '📊', url: '/dashboard' },
    { label: 'Enviar receita', icon: '📷', url: '/ocr' },
    { label: 'Pacientes', icon: '👤', url: '/pacientes', role: 'ADMIN' },
    { label: 'Médicos', icon: '👨‍⚕️', url: '/medicos', role: 'ADMIN' },
    { label: 'Medicamentos', icon: '💊', url: '/medicamentos', role: 'ADMIN' },
    { label: 'Unidades gestoras', icon: '🏥', url: '/unidades-gestoras', role: 'ADMIN' },
    { label: 'Tipos de fraude', icon: '⚠️', url: '/tipos-fraude', role: 'ADMIN' },
    { label: 'Receitas', icon: '📋', url: '/receitas', role: 'ADMIN' },
    { label: 'Análises', icon: '🔎', url: '/analises', role: 'ADMIN' },
    { label: 'Talões ativos', icon: '📗', url: '/taloes-ativos', role: 'ADMIN' },
    { label: 'Talões suspensos', icon: '📕', url: '/taloes-suspensos', role: 'ADMIN' },
    { label: 'Fraudes', icon: '⚠️', url: '/fraudes', role: 'ADMIN' },
    { label: 'Usuários', icon: '👥', url: '/usuarios', role: 'ADMIN' },
    { label: 'Condições de teste', icon: '⚙️', url: '/condicoes-teste', role: 'ADMIN' },
    { label: 'Cenários de teste', icon: '🧪', url: '/cenarios-teste', role: 'ADMIN' },
    { label: 'Auditoria', icon: '📜', url: '/auditoria', role: 'ADMIN' },
  ];

  protected visibleItems(): SidebarItem[] {
    return this.items.filter((item) => {
      if (!item.role) return true;
      return this.authService.hasRole(item.role);
    });
  }

  toggle(): void {
    this.collapsed.update((c: boolean) => !c);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
