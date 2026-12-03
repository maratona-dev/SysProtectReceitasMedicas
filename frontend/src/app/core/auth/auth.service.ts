import { Injectable, signal, computed, effect } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse, MfaVerificationRequest } from '../models/auth.model';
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

  /** Verifies the password and returns either an MFA challenge or an authenticated session. */
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    this.statusSignal.set('authenticating');
    this.setError(null);

    try {
      const response = await firstValueFrom(
        this.http.post<LoginResponse>(`${this.baseUrl}/auth/login`, credentials),
      );
      if (response.stage === 'MFA_SETUP_REQUIRED' || response.stage === 'MFA_REQUIRED') {
        if (!response.challengeToken) {
          throw new Error('A resposta de autenticação não contém um desafio MFA.');
        }
        this.setAuthenticated(null, null);
        return response;
      }
      this.acceptAuthenticatedResponse(response, credentials.username);
      return response;
    } catch (error: unknown) {
      this.handleAuthenticationError(error);
    }
  }

  async completeMfa(challenge: MfaVerificationRequest): Promise<LoginResponse> {
    this.statusSignal.set('authenticating');
    this.setError(null);
    try {
      const response = await firstValueFrom(
        this.http.post<LoginResponse>(`${this.baseUrl}/auth/mfa/verify`, challenge),
      );
      if (response.stage !== 'AUTHENTICATED') {
        throw new Error('A verificação MFA não concluiu a autenticação.');
      }
      this.acceptAuthenticatedResponse(response, '');
      return response;
    } catch (error: unknown) {
      this.handleAuthenticationError(error);
    }
  }

  private acceptAuthenticatedResponse(response: LoginResponse, fallbackUsername: string): void {
    if (!response?.accessToken) {
      throw new Error('Resposta de autenticação inválida.');
    }
    const payload = decodeJwtPayload(response.accessToken);
    if (!payload?.sub) {
      throw new Error('O servidor retornou um token inválido.');
    }
    const role = response.role || payload.role;
    if (!role) {
      throw new Error('O token não contém o perfil do usuário.');
    }
    const username = response.username || fallbackUsername || payload.sub;
    const user: AuthUser = {
      id: payload.sub,
      username,
      fullName: username,
      enabled: true,
      roles: [{ id: '', name: role, enabled: true }],
      unidadesGestoras: [],
    };
    this.setAuthenticated(user, response.accessToken);
  }

  private handleAuthenticationError(error: unknown): never {
    this.setAuthenticated(null, null);
    const apiError = this.extractApiError(error);
    this.setError(apiError);
    this.statusSignal.set('error');
    throw apiError;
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
    const normalize = (value: string) => value.replace(/^ROLE_/, '').toUpperCase();
    return !!user?.roles.some((r: UserRole) => normalize(r.name) === normalize(role));
  }

  /**
   * Verifica se o usuário possui qualquer uma das roles informadas.
   */
  hasAnyRole(roles: string[]): boolean {
    const user = this.userSignal();
    const normalize = (value: string) => value.replace(/^ROLE_/, '').toUpperCase();
    const allowed = new Set(roles.map(normalize));
    return !!user?.roles.some((r: UserRole) => allowed.has(normalize(r.name)));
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
    const body = (error as { error?: ApiError })?.error;
    if (body && typeof body.status === 'number') {
      return body as ApiError;
    }
    return {
      status: 0,
      error: 'Erro desconhecido',
      message: error instanceof Error ? error.message : 'Erro ao processar a requisição',
      timestamp: new Date().toISOString(),
    };
  }
}
