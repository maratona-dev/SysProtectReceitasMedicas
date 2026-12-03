import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { SidebarComponent } from '../sidebar/sidebar.component';
import { HeaderComponent } from '../header/header.component';
import { ToastComponent } from '../../shared/components/toast/toast.component';
import { SidebarService } from '../sidebar/sidebar.service';

@Component({
  selector: 'app-main-layout',
  imports: [CommonModule, RouterOutlet, SidebarComponent, HeaderComponent, ToastComponent],
  template: `
    <app-sidebar></app-sidebar>

    <div
      class="layout__body"
      [class.layout__body--sidebar-open]="!sidebarService.collapsed$()"
    >
      <div
        class="layout__overlay"
        *ngIf="!sidebarService.collapsed$()"
        (click)="closeSidebar()"
        aria-hidden="true"
      ></div>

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
        position: relative;
      }
      .layout__main {
        flex: 1;
        padding: var(--space-6);
        margin-left: var(--sidebar-width, 260px);
        transition: margin-left 0.2s ease;
      }
      @media (max-width: 768px) {
        .layout__main {
          margin-left: 0;
        }
        .layout__overlay {
          display: none;
          position: fixed;
          inset: 0;
          background: rgba(0, 0, 0, 0.3);
          z-index: 45;
        }
        .layout__body--sidebar-open .layout__overlay {
          display: block;
        }
      }
    `,
  ],
})
export class MainLayoutComponent {
  readonly sidebarService = inject(SidebarService);

  closeSidebar(): void {
    this.sidebarService.setCollapsed(true);
  }
}
