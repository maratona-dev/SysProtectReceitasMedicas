import { Injectable, signal } from '@angular/core';

/**
 * Estado compartilhado da sidebar (aberto/colapsado).
 * Permite que o MainLayout saiba se deve reservar espaço para a sidebar
 * e permite que qualquer componente solicite o fechamento da sidebar em mobile.
 */
@Injectable({ providedIn: 'root' })
export class SidebarService {
  private readonly collapsed = signal(false);

  readonly collapsed$ = this.collapsed.asReadonly();

  isCollapsed(): boolean {
    return this.collapsed();
  }

  setCollapsed(value: boolean): void {
    this.collapsed.set(value);
  }

  toggle(): void {
    this.collapsed.update((c) => !c);
  }
}
