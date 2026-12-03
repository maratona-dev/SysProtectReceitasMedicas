import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { SidebarComponent } from '../sidebar/sidebar.component';
import { HeaderComponent } from '../header/header.component';
import { ToastComponent } from '../../shared/components/toast/toast.component';

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, SidebarComponent, HeaderComponent, ToastComponent],
  template: `
    <app-sidebar></app-sidebar>
    <app-header></app-header>

    <div class="layout__body">
      <main class="layout__main">
        <router-outlet />
      </main>
    </div>

    <app-toast></app-toast>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .layout__body {
        display: flex;
        flex-direction: column;
        min-height: 100vh;
      }
      .layout__main {
        flex: 1;
        padding: var(--space-6);
        margin-left: var(--sidebar-width, 260px);
      }
      @media (max-width: 768px) {
        .layout__main {
          margin-left: 0;
        }
      }
    `,
  ],
})
export class MainLayoutComponent {}
