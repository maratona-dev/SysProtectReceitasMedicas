import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn } from '@angular/router';
import { AuthService } from '../auth/auth.service';

/**
 * Permite o acesso apenas se o usuário estiver autenticado.
 * Caso contrário, redireciona para o login.
 */
export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  if (authService.isAuthenticated()) {
    return true;
  }
  authService.logout();
  return false;
};

/**
 * Permite o carregamento de rotas lazy apenas se autenticado.
 */
export const authMatchGuard: CanMatchFn = () => {
  const authService = inject(AuthService);
  return authService.isAuthenticated();
};
