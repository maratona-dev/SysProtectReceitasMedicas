import { inject } from '@angular/core';
import {
  HttpEvent,
  HttpHandlerFn,
  HttpInterceptorFn,
  HttpRequest,
  HttpErrorResponse,
} from '@angular/common/http';
import { catchError, Observable, switchMap, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../auth/auth.service';
import { Router } from '@angular/router';

/**
 * AuthInterceptor
 * - Anexa o token JWT (Bearer) às requisições da API.
 * - Não envia token para domínios externos nem para endpoints públicos de auth.
 * - Ao receber 401, tenta renovar o access token via /refresh (cookie HttpOnly).
 * - Coordena o refresh: apenas uma renovação por vez; requisições concorrentes
 *   aguardam e repetem com o novo token.
 * - Se o refresh falhar, desloga o usuário.
 */
export const authInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
): Observable<HttpEvent<unknown>> => {
  const auth = inject(AuthService);
  const router = inject(Router);

  const isAuthEndpoint = req.url.includes('/api/v1/auth/');
  const isExternal = /^https?:\/\//i.test(req.url);

  let request = req;
  const token = auth.getToken();

  if (token && !isAuthEndpoint && !isExternal) {
    request = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    });
  }

  return next(request).pipe(
    catchError((err: HttpErrorResponse) => {
      // Somente 401 de endpoints da API (não auth) dispara renovação.
      if (err.status !== 401 || isAuthEndpoint || isExternal) {
        return throwError(() => err);
      }

      // Tenta renovar o token (aguarda o lock se já houver um refresh em curso).
      return auth.refreshWithLock().pipe(
        switchMap(() => {
          const newToken = auth.getToken();
          if (!newToken) {
            return throwError(() => err);
          }
          const retried = req.clone({
            setHeaders: {
              Authorization: `Bearer ${newToken}`,
            },
          });
          return next(retried);
        }),
        catchError((refreshErr) => {
          // Refresh falhou: encerra a sessão.
          auth.logoutSilent();
          void router.navigateByUrl('/login');
          return throwError(() => refreshErr);
        })
      );
    })
  );
};
