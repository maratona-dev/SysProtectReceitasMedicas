import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./fraudes-list.page').then((m) => m.FraudesListPageComponent),
  },
  {
    path: ':id',
    loadComponent: () =>
      import('./fraude-detail.page').then((m) => m.FraudeDetailPageComponent),
  },
];
