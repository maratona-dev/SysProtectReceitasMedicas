import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { noAuthGuard } from './core/guards/no-auth.guard';
import { MainLayoutComponent } from './layout';

export const routes: Routes = [
  // ====================================================================
  // Rotas públicas — sem layout administrativo
  // ====================================================================
  {
    path: 'login',
    loadComponent: () =>
      import('./features/login/login.page').then((m) => m.LoginPage),
    canMatch: [noAuthGuard],
    data: { title: 'Login' },
  },
  {
    path: 'access-denied',
    loadComponent: () =>
      import('./features/access-denied/access-denied.page').then(
        (m) => m.AccessDeniedPage
      ),
    data: { title: 'Acesso Negado' },
  },
  {
    path: 'not-found',
    loadComponent: () =>
      import('./features/not-found/not-found.page').then(
        (m) => m.NotFoundPage
      ),
    data: { title: 'Não Encontrado' },
  },

  // ====================================================================
  // Rotas autenticadas — envolvidas pelo MainLayoutComponent
  // ====================================================================
  {
    path: '',
    component: MainLayoutComponent,
    canMatch: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },

      // Funcionais (ADMIN e USER)
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/dashboard/dashboard.page').then(
            (m) => m.DashboardPage
          ),
        data: { title: 'Dashboard' },
      },
      {
        path: 'pacientes',
        loadComponent: () =>
          import('./features/pacientes/pacientes.page').then(
            (m) => m.PacientesPage
          ),
        data: { title: 'Pacientes' },
      },
      {
        path: 'medicos',
        loadComponent: () =>
          import('./features/medicos/medicos.page').then(
            (m) => m.MedicosPage
          ),
        data: { title: 'Médicos' },
      },
      {
        path: 'medicamentos',
        loadComponent: () =>
          import('./features/medicamentos/medicamentos.page').then(
            (m) => m.MedicamentosPage
          ),
        data: { title: 'Medicamentos' },
      },
      {
        path: 'receitas',
        loadComponent: () =>
          import('./features/receitas/receitas.page').then(
            (m) => m.ReceitasPage
          ),
        data: { title: 'Receitas Médicas' },
      },
      {
        path: 'analises',
        loadComponent: () =>
          import('./features/analises/analises.page').then(
            (m) => m.AnalisesPage
          ),
        data: { title: 'Análises' },
      },
      {
        path: 'fraudes',
        loadComponent: () =>
          import('./features/fraudes/fraudes.page').then(
            (m) => m.FraudesPage
          ),
        data: { title: 'Fraudes' },
      },

      // Administrativas (somente ADMIN)
      {
        path: 'usuarios',
        loadComponent: () =>
          import('./features/usuarios/usuarios.page').then(
            (m) => m.UsuariosPage
          ),
        data: { roles: ['ADMIN'], title: 'Usuários' },
      },
      {
        path: 'regras',
        loadComponent: () =>
          import('./features/regras/regras.page').then((m) => m.RegrasPage),
        data: { roles: ['ADMIN'], title: 'Regras de Validação' },
      },
      {
        path: 'auditoria',
        loadComponent: () =>
          import('./features/auditoria/auditoria.page').then(
            (m) => m.AuditoriaPage
          ),
        data: { roles: ['ADMIN'], title: 'Auditoria' },
      },
    ],
  },

  // Curinga
  { path: '**', redirectTo: 'not-found' },
];
