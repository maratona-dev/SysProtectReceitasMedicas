import { Routes } from '@angular/router';
import { authGuard, authMatchGuard } from './core/guards/auth.guard';
import { noAuthGuard } from './core/guards/no-auth.guard';
import { adminGuard, adminMatchGuard } from './core/guards/admin.guard';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { FeaturePlaceholderPageComponent } from './shared/components/feature-placeholder/feature-placeholder.page';
import { AdminCatalogPageComponent } from './features/admin/admin-catalog.page';
import { UsersPageComponent } from './features/admin/users.page';
import { AuditPageComponent } from './features/admin/audit.page';

export const routes: Routes = [
  // --- Área pública (sem layout autenticado) ---
  {
    path: 'login',
    loadComponent: () =>
      import('./features/login/login.page').then((m) => m.LoginPageComponent),
    canActivate: [noAuthGuard],
    data: { title: 'Login - SysProtect' },
  },

  {
    path: '403',
    loadComponent: () =>
      import('./features/access-denied/access-denied.page').then(
        (m) => m.AccessDeniedPageComponent
      ),
    data: { title: 'Acesso negado - SysProtect' },
  },
  {
    path: '404',
    loadComponent: () =>
      import('./features/not-found/not-found.page').then((m) => m.NotFoundPageComponent),
    data: { title: 'Não encontrado - SysProtect' },
  },

  // --- Área autenticada (envolvida pelo MainLayout) ---
  {
    path: '',
    component: MainLayoutComponent,
    canMatch: [authMatchGuard],
    canActivateChild: [authGuard],
    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      {
        path: 'dashboard',
        loadComponent: () =>
          import('./features/dashboard/dashboard.page').then(
            (m) => m.DashboardPageComponent
          ),
        data: { title: 'Dashboard - SysProtect' },
      },
      {
        path: 'ocr',
        loadComponent: () =>
          import('./features/receitas/ocr-submission.page').then(
            (m) => m.OcrSubmissionPageComponent
          ),
        data: { title: 'Enviar receita - SysProtect' },
      },
      {
        path: 'receitas',
        canMatch: [authMatchGuard, adminMatchGuard],
        canActivateChild: [adminGuard],
        loadChildren: () =>
          import('./features/receitas/receitas.routes').then((m) => m.routes),
        data: { title: 'Receitas - SysProtect' },
      },
      {
        path: 'fraudes',
        canMatch: [authMatchGuard, adminMatchGuard],
        canActivateChild: [adminGuard],
        loadChildren: () =>
          import('./features/fraudes/fraudes.routes').then((m) => m.routes),
        data: { title: 'Fraudes - SysProtect' },
      },
      {
        path: 'pacientes',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Pacientes', catalog: 'pacientes' },
      },
      {
        path: 'medicos',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Médicos', catalog: 'medicos' },
      },
      {
        path: 'medicamentos',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Medicamentos', catalog: 'medicamentos' },
      },
      {
        path: 'unidades-gestoras',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Unidades gestoras', catalog: 'unidades-gestoras' },
      },
      {
        path: 'tipos-fraude',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Tipos de fraude', catalog: 'tipos-fraude' },
      },
      {
        path: 'taloes-ativos',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Talões ativos', catalog: 'taloes-ativos' },
      },
      {
        path: 'taloes-suspensos',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Talões suspensos', catalog: 'taloes-suspensos' },
      },
      {
        path: 'condicoes-teste',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Condições de teste', catalog: 'condicoes-teste' },
      },
      {
        path: 'cenarios-teste',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AdminCatalogPageComponent,
        data: { title: 'Cenários de teste', catalog: 'cenarios-teste' },
      },
      {
        path: 'analises',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Análises',
          subtitle: 'Análises de receitas e detecção de fraudes',
          status: 'PARCIAL',
          detail:
            'As informações de análise estão acessíveis através da listagem de Receitas ' +
            '(campo situacaoAnalise) e de Fraudes. Um dashboard dedicado depende de endpoint próprio.',
        },
      },
      {
        path: 'usuarios',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: UsersPageComponent,
        data: { title: 'Usuários - SysProtect' },
      },
      {
        path: 'regras',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        redirectTo: 'condicoes-teste',
      },
      {
        path: 'auditoria',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: AuditPageComponent,
        data: { title: 'Auditoria - SysProtect' },
      },
    ],
  },

  // Coringa: rotas desconhecidas vão para 404
  { path: '**', redirectTo: '404' },
];
