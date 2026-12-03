import { inject } from '@angular/core';
import { CanActivateFn, Router, UrlTree } from '@angular/router';
import { Observable, of, switchMap } from 'rxjs';
import { map } from 'rxjs/operators';
import { AuthService } from '../auth/auth.service';

/**
 * NoAuthGuard
 * Permite o acesso apenas quando o usuário NÃO está autenticado.
 * Utilizado na rota de login: usuários já autenticados são redirecionados
 * ao dashboard. Aguarda a inicialização da sessão antes de decidir.
 */
export const noAuthGuard: CanActivateFn = (): Observable<boolean | UrlTree> => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.initializing$.pipe(
    switchMap((initializing) =>
      initializing ? auth.isAuthenticated$ : of(!!auth.getToken())
    ),
    map((authenticated) => {
      if (!authenticated) {
        return true;
      }
      return router.parseUrl('/dashboard');
    })
  );
};
