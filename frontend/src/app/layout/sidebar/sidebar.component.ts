import { Component, input, output, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, RouterLinkActive, Router } from '@angular/router';
import { MenuItem, MenuService } from '../../core/services/menu.service';
import { User } from '../../core/models';

const CHEVRON_LEFT_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="15 18 9 12 15 6"></polyline></svg>';

const CHEVRON_RIGHT_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="9 18 15 12 9 6"></polyline></svg>';

const ICONS: Record<string, string> = {
  'layout-dashboard':
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="7" height="7"></rect><rect x="14" y="3" width="7" height="7"></rect><rect x="14" y="14" width="7" height="7"></rect><rect x="3" y="14" width="7" height="7"></rect></svg>',
  users:
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path><circle cx="9" cy="7" r="4"></circle><path d="M23 21v-2a4 4 0 0 0-3-3.87"></path><path d="M16 3.13a4 4 0 0 1 0 7.75"></path></svg>',
  'user-md':
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 11v7H4v-7l5-4.7 5 4.7v7h-5z"></path><path d="M12 7v7"></path></svg>',
  pills:
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22h4v-8h-4z"></path><path d="M12 14v-2l4 2-4-2z"></path></svg>',
  prescription:
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 15V4H6v11c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2z"></path><line x1="6" y1="8" x2="18" y2="8"></line><line x1="10" y1="12" x2="14" y2="12"></line></svg>',
  'chart-investigation':
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="12" x2="12" y2="3"></line><line x1="12" y1="12" x2="17.5" y2="5.53"></line><line x1="12" y1="12" x2="20.88" y2="14.37"></line><line x1="12" y1="12" x2="18.09" y2="19.27"></line><line x1="20.88" y1="5.53" x2="22.4" y2="7.05"></line></svg>',
  'alert-triangle':
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m21.73 18.08-13.39-7.68a1 1 0 0 0-1.66 0l-13.39 7.68a1 1 0 0 0-0.16 1.02l1.64 9.53a1 1 0 0 0 1 0.76h19a1 1 0 0 0 1-0.76l1.64-9.53a1 1 0 0 0-0.16-1.02z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>',
  rule:
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="21" y1="11" x2="12" y2="2"></line><line x1="9" y1="21" x2="12" y2="22"></line><line x1="8" y1="11" x2="3" y2="2"></line></svg>',
  'user-shield':
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path><circle cx="12" cy="8" r="7"></circle></svg>',
  'book-open':
    '<svg xmlns="http://www.w3.org/2000/svg" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"></path><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"></path></svg>',
};

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css',
})
export class SidebarComponent {
  readonly collapsed = input(false);
  readonly user = input<User | null>(null);
  readonly toggle = output<void>();

  readonly menuService = new MenuService();
  readonly items: MenuItem[] = this.menuService.getAllItems();
  private readonly router = inject(Router);

  readonly iconFor = (key: string): string =>
    ICONS[key] || ICONS['users'];

  readonly isCollapsed = () => this.collapsed();

  readonly CHEVRON_LEFT_SVG = CHEVRON_LEFT_SVG;
  readonly CHEVRON_RIGHT_SVG = CHEVRON_RIGHT_SVG;

  readonly roleLabel = (role: string | undefined | null): string => {
    if (!role) return '—';
    return role === 'ADMIN' ? 'Administrador' : 'Usuário';
  };

  readonly isActive = (route: string): boolean => {
    return this.router.isActive('/' + route, {
      paths: 'exact',
      queryParams: 'ignored',
      fragment: 'ignored',
      matrixParams: 'ignored',
    });
  };
}
