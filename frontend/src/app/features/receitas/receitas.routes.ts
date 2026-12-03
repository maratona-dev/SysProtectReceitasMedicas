import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./receitas-list.page').then((m) => m.ReceitasListPageComponent),
  },
  {
    path: 'nova',
    loadComponent: () =>
      import('./receita-create.page').then((m) => m.ReceitaCreatePageComponent),
  },
  {
    path: ':id',
    loadComponent: () =>
      import('./receita-detail.page').then((m) => m.ReceitaDetailPageComponent),
  },
];
