import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import type { UserRole } from '../models';

/**
 * RoleGuard
 * Permite o acesso apenas quando o perfil do usuário está entre os perfis
 * informados em `data.roles` da rota.
 * Exemplo: { path: 'usuarios', ..., data: { roles: ['ADMIN'] } }
 *
 * A autorização definitiva permanece no backend. Este guard é apenas para
 * experiência de navegação no frontend.
 */
export const roleGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const allowedRoles = (
    (route.data?.['roles'] as UserRole[] | undefined) ?? []
  ).filter((r): r is UserRole => r === 'ADMIN' || r === 'USER');

  if (allowedRoles.length === 0 || auth.hasAnyRole(allowedRoles)) {
    return true;
  }

  return router.parseUrl('/access-denied');
};
