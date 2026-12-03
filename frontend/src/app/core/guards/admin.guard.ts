import { inject } from '@angular/core';
import { CanActivateFn, CanMatchFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

/**
 * Permite o acesso apenas se o usuário possuir a role ADMIN.
 */
export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  if (authService.isAuthenticated() && authService.hasRole('ADMIN')) {
    return true;
  }
  return inject(Router).createUrlTree(['/403']);
};

export const adminMatchGuard: CanMatchFn = () => {
  const authService = inject(AuthService);
  return authService.isAuthenticated() && authService.hasRole('ADMIN')
    ? true
    : inject(Router).createUrlTree(['/403']);
};
