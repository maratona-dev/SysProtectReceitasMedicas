import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';
import { Observable, of, switchMap } from 'rxjs';
import { map, catchError } from 'rxjs/operators';
import { AuthService } from '../auth/auth.service';

/**
 * AuthGuard
 * Permite o acesso apenas quando há token de autenticação válido.
 * Aguarda a inicialização da sessão (restauração via refresh token) antes
 * de decidir. Usuários não autenticados são redirecionados ao login.
 */
export const authGuard: CanActivateFn = (): Observable<boolean | UrlTree> => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.initializing$.pipe(
    switchMap((initializing) =>
      initializing ? auth.isAuthenticated$ : of(!!auth.getToken())
    ),
    map((authenticated) => {
      if (authenticated) {
        return true;
      }
      return router.parseUrl('/login');
    }),
    catchError(() => of(router.parseUrl('/login')))
  );
};
