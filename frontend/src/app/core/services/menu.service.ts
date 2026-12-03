import { Injectable } from '@angular/core';
import { UserRole } from '../models';

export interface MenuItem {
  label: string;
  route: string;
  icon: string;
  roles: UserRole[];
  badge?: string;
  exact?: boolean;
}

/**
 * MenuService
 * Fornece os itens da navegação lateral, filtrados pelo perfil do usuário.
 * Itens administrativos (usuários, regras, auditoria) são visíveis apenas
 * para o perfil ADMIN.
 */
@Injectable({ providedIn: 'root' })
export class MenuService {
  private readonly items: MenuItem[] = [
    {
      label: 'Dashboard',
      route: 'dashboard',
      icon: 'layout-dashboard',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Pacientes',
      route: 'pacientes',
      icon: 'users',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Médicos',
      route: 'medicos',
      icon: 'user-md',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Medicamentos',
      route: 'medicamentos',
      icon: 'pills',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Receitas Médicas',
      route: 'receitas',
      icon: 'prescription',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Análises',
      route: 'analises',
      icon: 'chart-investigation',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Fraudes',
      route: 'fraudes',
      icon: 'alert-triangle',
      roles: ['ADMIN', 'USER'],
    },
    {
      label: 'Regras de Validação',
      route: 'regras',
      icon: 'rule',
      roles: ['ADMIN'],
    },
    {
      label: 'Usuários',
      route: 'usuarios',
      icon: 'user-shield',
      roles: ['ADMIN'],
    },
    {
      label: 'Auditoria',
      route: 'auditoria',
      icon: 'book-open',
      roles: ['ADMIN'],
    },
  ];

  getItemsFor(role: UserRole | null): MenuItem[] {
    if (!role) {
      return [];
    }
    return this.items.filter((item) => item.roles.includes(role));
  }

  getAllItems(): MenuItem[] {
    return this.items;
  }
}
