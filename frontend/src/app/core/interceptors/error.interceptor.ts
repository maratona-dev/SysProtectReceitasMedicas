import { inject } from '@angular/core';
import {
  HttpInterceptorFn,
  HttpErrorResponse,
} from '@angular/common/http';
import { Observable, catchError, throwError } from 'rxjs';
import { Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { ApiError } from '../models/api-error.model';

/**
 * Tratamento global de erros HTTP.
 * - 401: encerra sessão e redireciona para login.
 * - 403: redireciona para página 403.
 * - 404: redireciona para página 404 (navegação).
 * - Outros: propaga o erro tratado para o caller exibir feedback.
 *
 * Os erros não são silenciados.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const authService = inject(AuthService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const apiError = extractApiError(error);

      // Não trata erros de rede (sem resposta do servidor) como 403/404.
      if (error.status === 0) {
        return throwError(() => apiError);
      }

      // Erros do endpoint de login são tratados pelo próprio componente de login,
      // que exibe a mensagem específica (usuário não encontrado, senha inválida, etc.).
      const isLoginEndpoint = req.urlWithParams.includes('/auth/login');

      switch (error.status) {
        case 401:
          if (!isLoginEndpoint) {
            authService.logout();
          }
          break;
        case 403:
          if (!isLoginEndpoint) {
            router.navigate(['/403']);
          }
          break;
        case 404:
          if (req.urlWithParams.includes('/api/')) {
            break;
          }
          if (!isLoginEndpoint) {
            router.navigate(['/404']);
          }
          break;
      }

      return throwError(() => apiError);
    })
  );
};

function extractApiError(error: HttpErrorResponse): ApiError {
  const body = error.error as Partial<ApiError> | undefined;

  if (body && typeof body.status === 'number') {
    return body as ApiError;
  }

  return {
    status: error.status || 0,
    error: statusText(error.status),
    message:
      body?.message ||
      (error instanceof Error ? error.message : 'Erro ao processar a requisição'),
    timestamp: new Date().toISOString(),
  };
}

function statusText(status: number): string {
  switch (status) {
    case 400:
      return 'Erro de validação';
    case 401:
      return 'Não autorizado';
    case 403:
      return 'Acesso negado';
    case 404:
      return 'Não encontrado';
    case 409:
      return 'Conflito';
    case 422:
      return 'Entidade não processável';
    case 500:
      return 'Erro interno do servidor';
    default:
      return 'Erro na requisição';
  }
}
