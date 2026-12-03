import { Routes } from '@angular/router';
import { authGuard, authMatchGuard } from './core/guards/auth.guard';
import { noAuthGuard } from './core/guards/no-auth.guard';
import { adminGuard, adminMatchGuard } from './core/guards/admin.guard';
import { MainLayoutComponent } from './layout/main-layout/main-layout.component';
import { FeaturePlaceholderPageComponent } from './shared/components/feature-placeholder/feature-placeholder.page';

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
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Pacientes',
          subtitle: 'Cadastro e consulta de pacientes',
          status: 'SEM_ENDPOINT',
          detail:
            'O backend possui serviço e repositório de Paciente, mas não expõe controller HTTP. ' +
            'Rota e componente estão prontos para consumir o endpoint quando implementado.',
        },
      },
      {
        path: 'medicos',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Médicos',
          subtitle: 'Cadastro e consulta de médicos',
          status: 'SEM_ENDPOINT',
          detail:
            'O backend possui serviço e repositório de Médico, mas não expõe controller HTTP. ' +
            'Rota e componente estão prontos para consumir o endpoint quando implementado.',
        },
      },
      {
        path: 'medicamentos',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Medicamentos',
          subtitle: 'Cadastro e consulta de medicamentos',
          status: 'SEM_ENDPOINT',
          detail:
            'O backend possui serviço e repositório de Medicamento, mas não expõe controller HTTP. ' +
            'Rota e componente estão prontos para consumir o endpoint quando implementado.',
        },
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
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Usuários',
          subtitle: 'Gerenciamento de usuários e perfis',
          status: 'SEM_ENDPOINT',
          detail:
            'Apenas para o perfil ADMIN. O backend possui serviço e repositório de AppUser, ' +
            'mas não expõe controller HTTP. Rota e componente estão prontos.',
        },
      },
      {
        path: 'regras',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Regras de Detecção',
          subtitle: 'Cenários e condições de teste de fraude',
          status: 'DISPONIVEL',
          detail:
            'Os endpoints /api/v1/cenarios-teste e /api/v1/condicoes-teste estão implementados ' +
            '(escrita restrita ao perfil ADMIN). A interface dedicada depende de service frontend.',
        },
      },
      {
        path: 'auditoria',
        canMatch: [adminMatchGuard],
        canActivateChild: [adminGuard],
        component: FeaturePlaceholderPageComponent,
        data: {
          title: 'Auditoria',
          subtitle: 'Log de operações e alterações',
          status: 'SEM_ENDPOINT',
          detail:
            'Não há serviço nem controller de auditoria implementados no backend. ' +
            'Estrutura aguardando definição do contrato.',
        },
      },
    ],
  },

  // Coringa: rotas desconhecidas vão para 404
  { path: '**', redirectTo: '404' },
];
