import { Component, signal, inject, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, Router, NavigationEnd } from '@angular/router';
import { filter, map } from 'rxjs';
import { SidebarComponent } from '../sidebar/sidebar.component';
import { HeaderComponent } from '../header/header.component';
import { FooterComponent } from '../footer/footer.component';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    SidebarComponent,
    HeaderComponent,
    FooterComponent,
  ],
  templateUrl: './main-layout.component.html',
  styleUrl: './main-layout.component.css',
})
export class MainLayoutComponent {
  readonly auth = inject(AuthService);
  readonly user = this.auth.user$;
  private readonly router = inject(Router);

  readonly sidebarOpen = signal(false);

  readonly title = signal('SysProtect');

  readonly isSidebarOpen = () => this.sidebarOpen();

  readonly toggleSidebar = () => this.sidebarOpen.update((v) => !v);

  readonly onLogout = () => {
    this.auth.logout();
    this.sidebarOpen.set(false);
  };

  constructor() {
    const titleByRoute: Record<string, string> = {
      dashboard: 'Dashboard',
      pacientes: 'Pacientes',
      medicos: 'Médicos',
      medicamentos: 'Medicamentos',
      receitas: 'Receitas Médicas',
      analises: 'Análises',
      fraudes: 'Fraudes',
      usuarios: 'Usuários',
      regras: 'Regras de Validação',
      auditoria: 'Auditoria',
    };

    const updateTitle = () => {
      const path = this.router.url.split('/')[1] || 'dashboard';
      this.title.set(titleByRoute[path] ?? 'SysProtect');
    };

    // Atualiza título ao navegar
    this.router.events
      .pipe(
        filter((e) => e instanceof NavigationEnd),
        map(() => this.router.routerState.root)
      )
      .subscribe(() => {
        const firstChild = this.router.routerState.root.firstChild;
        const data =
          firstChild?.snapshot?.data as Record<string, unknown> | undefined;
        const dataTitle = data?.['title'] as string | undefined;
        if (dataTitle) {
          this.title.set(dataTitle);
        } else {
          updateTitle();
        }
      });

    // Inicial
    updateTitle();
  }
}
