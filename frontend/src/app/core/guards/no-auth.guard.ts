import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

/**
 * Permite o acesso apenas se o usuário NÃO estiver autenticado.
 * Usado na página de login: usuários já autenticados vão para o dashboard.
 */
export const noAuthGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  if (!authService.isAuthenticated()) {
    return true;
  }
  const router = inject(Router);
  return router.createUrlTree([
    authService.hasRole('ADMIN') ? '/dashboard' : '/ocr',
  ]);
};
