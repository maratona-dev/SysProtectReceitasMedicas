import { Injectable, signal, computed, effect } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse } from '../models/auth.model';
import { AuthUser, UserRole, JwtPayload } from '../models/user.model';
import { ApiError } from '../models/api-error.model';

/**
 * Decodifica o payload de um JWT sem validar assinatura.
 * Usado apenas para ler claims (role, exp) do lado do cliente.
 */
function decodeJwtPayload(token: string): JwtPayload | null {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) {
      return null;
    }
    const base64Url = parts[1];
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    );
    return JSON.parse(json);
  } catch {
    return null;
  }
}

export type AuthStatus = 'authenticating' | 'authenticated' | 'unauthenticated' | 'error';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly baseUrl = `${environment.apiUrl}${environment.apiPrefix}`;
  private token: string | null = null;

  private readonly statusSignal = signal<AuthStatus>('unauthenticated');
  private readonly userSignal = signal<AuthUser | null>(null);
  private readonly errorSignal = signal<ApiError | null>(null);

  readonly status = this.statusSignal.asReadonly();
  readonly user = this.userSignal.asReadonly();
  readonly error = this.errorSignal.asReadonly();

  readonly isAuthenticated = computed(() => this.statusSignal() === 'authenticated');
  readonly isUnauthenticated = computed(() => this.statusSignal() === 'unauthenticated');

  constructor(private readonly http: HttpClient, private readonly router: Router) {
    // Restaura sessão em memória ao iniciar a aplicação, se houver token.
    // O token nunca é lido de localStorage/sessionStorage (regra de segurança).
    const stored = this.getTokenFromMemory();
    if (stored) {
      this.token = stored;
      const payload = decodeJwtPayload(stored);
      if (payload && this.isTokenExpired(payload)) {
        this.logout();
      } else {
        this.statusSignal.set('authenticated');
      }
    }

    // Limpa o estado de erro sempre que a autenticação muda.
    effect(() => {
      this.statusSignal();
      this.errorSignal.set(null);
    }, { allowSignalWrites: true });
  }

  /**
   * Retorna o token de acesso atual (apenas para uso interno do interceptor).
   * O token vive exclusivamente em memória.
   */
  getAccessToken(): string | null {
    return this.token;
  }

  private getTokenFromMemory(): string | null {
    return this.token;
  }

  private setToken(token: string): void {
    this.token = token;
  }

  private clearToken(): void {
    this.token = null;
  }

  private isTokenExpired(payload: JwtPayload): boolean {
    if (!payload.exp) {
      return false;
    }
    return Date.now() >= payload.exp * 1000;
  }

  private setAuthenticated(user: AuthUser | null, token: string | null): void {
    this.token = token;
    this.userSignal.set(user);
    this.statusSignal.set(token ? 'authenticated' : 'unauthenticated');
  }

  private setError(error: ApiError | null): void {
    this.errorSignal.set(error);
  }

  /**
   * Autentica o usuário.
   *
   * NOTA: o endpoint POST /api/v1/auth/login está permitido no SecurityConfig do
   * backend, mas NÃO possui controller implementado. Este serviço está pronto
   * para consumi-lo assim que o endpoint for exposto. Até lá, a autenticação
   * real não funcionará contra o backend.
   */
  login(credentials: LoginRequest): Promise<LoginResponse> {
    this.statusSignal.set('authenticating');
    this.setError(null);

    return firstValueFrom(
      this.http.post<LoginResponse>(`${this.baseUrl}/auth/login`, credentials)
    ).then((response) => {
        if (!response?.accessToken) {
          throw new Error('Resposta de autenticação inválida');
        }
        const payload = decodeJwtPayload(response.accessToken);
        const user: AuthUser | null = payload
          ? {
              id: payload.sub,
              username: credentials.username,
              fullName: credentials.username,
              enabled: true,
              roles: payload.role ? [{ id: '', name: payload.role, enabled: true }] : [],
              unidadesGestoras: [],
            }
          : null;
        this.setAuthenticated(user, response.accessToken);
        return response;
      })
      .catch((error: unknown) => {
        this.setAuthenticated(null, null);
        const apiError = this.extractApiError(error);
        this.setError(apiError);
        this.statusSignal.set('error');
        throw apiError;
      });
  }

  /**
   * Encerra a sessão. Remove o token da memória e redireciona para login.
   *
   * NOTA: não há endpoint de logout no backend. A limpeza é feita apenas
   * no cliente (memória).
   */
  logout(): void {
    this.setAuthenticated(null, null);
    this.router.navigate(['/login']);
  }

  /**
   * MODO DE DESENVOLVIMENTO — APENAS para testar a interface sem backend.
   * Simula um login bem-sucedido definindo o usuário em memória, sem chamar
   * a API. Não use em produção. O backend ainda não expõe /api/v1/auth/login.
   */
  loginDev(username: string, role: string): void {
    const user: AuthUser = {
      id: 'dev-' + username,
      username,
      fullName: username,
      enabled: true,
      roles: [{ id: 'dev', name: role, enabled: true }],
      unidadesGestoras: [],
    };
    // Token fictício (não é um JWT válido, serve apenas para o interceptor
    // enviar Authorization e para a UI exibir o usuário logado).
    this.setAuthenticated(user, 'dev-token-' + username);
    this.router.navigate(['/dashboard']);
  }

  /**
   * Recupera o perfil do usuário autenticado.
   *
   * NOTA: não há endpoint de perfil no backend. Retorna o usuário armazenado
   * em memória no momento do login.
   */
  getCurrentUser(): AuthUser | null {
    return this.userSignal();
  }

  /**
   * Verifica se o usuário possui determinada role.
   */
  hasRole(role: string): boolean {
    const user = this.userSignal();
    return !!user?.roles.some((r: UserRole) => r.name === role);
  }

  /**
   * Verifica se o usuário possui qualquer uma das roles informadas.
   */
  hasAnyRole(roles: string[]): boolean {
    const user = this.userSignal();
    return !!user?.roles.some((r: UserRole) => roles.includes(r.name));
  }

  /**
   * Verifica se o token expirou com base no claim exp (sem realizar refresh).
   */
  isTokenExpiredClient(): boolean {
    if (!this.token) {
      return true;
    }
    const payload = decodeJwtPayload(this.token);
    return !payload || this.isTokenExpired(payload);
  }

  private extractApiError(error: unknown): ApiError {
    // Caso 1: o erro já é um ApiError (veio do interceptor de erro HTTP).
    if (error && typeof error === 'object' && 'status' in error && 'message' in error) {
      return error as ApiError;
    }

    // Caso 2: o erro é um HttpErrorResponse com corpo ErroResponseDto.
    const httpError = error as { status?: number; error?: ApiError };
    const body = httpError?.error;

    if (body && typeof body.status === 'number') {
      if (typeof body.status === 'number' && !httpError.status) {
        return body as ApiError;
      }
      return { ...(body as ApiError), status: httpError.status ?? body.status };
    }

    return {
      status: httpError.status ?? 0,
      error: 'Erro desconhecido',
      message: error instanceof Error ? error.message : 'Erro ao processar a requisição',
      timestamp: new Date().toISOString(),
    };
  }
}
