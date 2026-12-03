import { inject } from '@angular/core';
import {
  HttpErrorResponse,
  HttpEvent,
  HttpHandlerFn,
  HttpInterceptorFn,
  HttpRequest,
} from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { catchError, Observable, throwError } from 'rxjs';

/**
 * ErrorInterceptor
 * Trata respostas de erro da API de forma centralizada:
 * - 403: redireciona à página de acesso negado.
 * - 401: (fallback) desloga o usuário e redireciona ao login, caso o
 *   AuthInterceptor não tenha conseguido renovar o token.
 *
 * Outros erros são apenas relançados para tratamento local do componente.
 */
export const errorInterceptor: HttpInterceptorFn = (
  req: HttpRequest<unknown>,
  next: HttpHandlerFn
): Observable<HttpEvent<unknown>> => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 403) {
        void router.navigateByUrl('/access-denied');
        return throwError(() => err);
      }

      if (err.status === 401) {
        // Fallback: se o refresh não conseguiu renovar, encerra a sessão.
        auth.logoutSilent();
        void router.navigateByUrl('/login');
        return throwError(() => err);
      }

      return throwError(() => err);
    })
  );
};
