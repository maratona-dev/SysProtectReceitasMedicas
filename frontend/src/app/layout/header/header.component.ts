import { Component, input, output, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/auth/auth.service';
import { User } from '../../core/models';

const HAMBURGER_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="3" y1="12" x2="21" y2="12"></line><line x1="3" y1="6" x2="21" y2="6"></line><line x1="3" y1="18" x2="21" y2="18"></line></svg>';

const SEARCH_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"></circle><line x1="21" y1="21" x2="16.65" y2="16.65"></line></svg>';

const CHEVRON_DOWN_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="6 9 12 15 18 9"></polyline></svg>';

const LOGOUT_SVG =
  '<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"></path><polyline points="16 17 21 12 16 7"></polyline><line x1="21" y1="12" x2="9" y2="12"></line></svg>';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './header.component.html',
  styleUrl: './header.component.css',
})
export class HeaderComponent {
  readonly title = input('');
  readonly user = input<User | null>(null);
  readonly toggleSidebar = output<void>();
  readonly logoutClicked = output<void>();

  readonly auth = inject(AuthService);

  readonly HAMBURGER_SVG = HAMBURGER_SVG;
  readonly SEARCH_SVG = SEARCH_SVG;
  readonly CHEVRON_DOWN_SVG = CHEVRON_DOWN_SVG;
  readonly LOGOUT_SVG = LOGOUT_SVG;

  readonly isUserMenuOpen = signal(false);

  onLogout(): void {
    this.auth.logout();
    this.isUserMenuOpen.set(false);
    this.logoutClicked.emit();
  }

  readonly toggleUserMenu = () =>
    this.isUserMenuOpen.update((v) => !v);

  readonly roleLabel = (role: string | undefined | null): string => {
    if (!role) return '—';
    return role === 'ADMIN' ? 'Administrador' : 'Usuário';
  };
}
