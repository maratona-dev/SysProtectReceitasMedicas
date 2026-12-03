import { Injectable } from '@angular/core';
import {
  BehaviorSubject,
  Observable,
  of,
  throwError,
} from 'rxjs';
import {
  catchError,
  distinctUntilChanged,
  filter,
  finalize,
  map,
  shareReplay,
  switchMap,
  take,
  tap,
} from 'rxjs/operators';
import {
  HttpClient,
  HttpErrorResponse,
} from '@angular/common/http';

import { environment } from '../../../environments/environment';
import {
  LoginRequest,
  AuthResponse,
  User,
  UserRole,
  JwtPayload,
} from '../models';

/**
 * AuthService - CAMADA DE AUTENTICAÇÃO REAL
 *
 * Comunica-se com o backend Spring Boot por meio de HttpClient.
 *
 * Estratégia de tokens:
 * - Access token JWT mantido SOMENTE em memória (BehaviorSubject).
 * - Refresh token armazenado em cookie HttpOnly pelo backend (Set-Cookie).
 *   O frontend NÃO lê nem grava o refresh token via JavaScript.
 * - Nenhum token é gravado em localStorage/sessionStorage.
 *
 * A renovação do access token é feita via POST /auth/refresh com
 * `withCredentials: true`, para que o navegador envie o cookie HttpOnly.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {

  private readonly apiUrl = `${environment.apiUrl}/auth`;

  private readonly tokenSubject = new BehaviorSubject<string | null>(null);
  private readonly userSubject = new BehaviorSubject<User | null>(null);

  // Lock de renovação: evita múltiplos chamadas concorrentes a /refresh.
  private readonly refreshLock = new BehaviorSubject<boolean>(false);
  private readonly refreshResult = new BehaviorSubject<Observable<AuthResponse> | null>(null);

  // Controle de inicialização da sessão (restauração via refresh token).
  private readonly initializing = new BehaviorSubject<boolean>(false);
  readonly initializing$ = this.initializing.asObservable();

  readonly token$ = this.tokenSubject.asObservable();
  readonly user$ = this.userSubject.asObservable();

  readonly isAuthenticated$ = this.tokenSubject.pipe(
    map((token) => !!token),
    distinctUntilChanged()
  );

  /** Emite true enquanto um refresh está em andamento. */
  readonly refreshing$ = this.refreshLock.asObservable();

  constructor(private readonly http: HttpClient) {}

  // ==================================================================
  // LOGIN
  // ==================================================================

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials, {
      withCredentials: true,
    }).pipe(
      tap((res) => {
        this.tokenSubject.next(res.accessToken);
        this.userSubject.next(new User(res.user));
      }),
      catchError((err: HttpErrorResponse) => {
        this.tokenSubject.next(null);
        this.userSubject.next(null);
        return throwError(() => err);
      }),
      shareReplay(1)
    );
  }

  // ==================================================================
  // REFRESH
  // ==================================================================

  refresh(): Observable<AuthResponse> {
    // Se já há um refresh em andamento, retorna o mesmo resultado para todos.
    const inProgress = this.refreshResult.value;
    if (inProgress && this.refreshLock.value) {
      return inProgress.pipe(take(1));
    }

    this.refreshLock.next(true);

    const result = this.http.post<AuthResponse>(`${this.apiUrl}/refresh`, {}, {
      withCredentials: true,
    }).pipe(
      tap((res) => {
        if (res?.accessToken) {
          this.tokenSubject.next(res.accessToken);
          this.userSubject.next(new User(res.user));
        }
      }),
      catchError((err: HttpErrorResponse) => {
        this.logoutSilent();
        return throwError(() => err);
      }),
      finalize(() => {
        // Libera o lock mesmo quando o refresh falha, evitando que a
        // aplicação fique permanentemente impossibilitada de renovar tokens.
        this.refreshLock.next(false);
        this.refreshResult.next(null);
      }),
      shareReplay(1)
    );

    this.refreshResult.next(result);
    return result;
  }

  /**
   * Renova o token aguardando o lock, se necessário. Usado pelo interceptor
   * para coordenar requisições concorrentes que recebem 401.
   */
  refreshWithLock(): Observable<AuthResponse> {
    return this.refreshLock.pipe(
      filter((locking) => !locking),
      take(1),
      switchMap(() => this.refresh())
    );
  }

  // ==================================================================
  // LOGOUT
  // ==================================================================

  logout(): Observable<void> {
    return this.http.post<void>(`${this.apiUrl}/logout`, {}, {
      withCredentials: true,
    }).pipe(
      tap(() => {
        this.logoutSilent();
      }),
      catchError((err) => {
        // Mesmo em caso de erro, limpa o estado local.
        this.logoutSilent();
        return throwError(() => err);
      })
    );
  }

  /** Limpa o estado local sem chamar o backend. */
  logoutSilent(): void {
    this.tokenSubject.next(null);
    this.userSubject.next(null);
  }

  /**
   * Inicializa a sessão ao carregar a aplicação. Tenta renovar o access token
   * usando o refresh token do cookie HttpOnly. Se falhar (ex.: cookie expirado),
   * o usuário permanece não autenticado e é redirecionado ao login pelos guards.
   */
  initialize(): Observable<boolean> {
    this.initializing.next(true);
    return this.refresh().pipe(
      map(() => true),
      catchError(() => {
        this.logoutSilent();
        return of(false);
      }),
      tap(() => this.initializing.next(false))
    );
  }

  // ==================================================================
  // ME
  // ==================================================================

  getCurrentUser(): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/me`).pipe(
      tap((user) => this.userSubject.next(user)),
      catchError((err: HttpErrorResponse) => {
        this.userSubject.next(null);
        return throwError(() => err);
      })
    );
  }

  // ==================================================================
  // ESTADO E PERFIS
  // ==================================================================

  getToken(): string | null {
    return this.tokenSubject.value;
  }

  getUser(): User | null {
    return this.userSubject.value;
  }

  isAuthenticated(): boolean {
    return !!this.tokenSubject.value;
  }

  getRole(): UserRole | null {
    const user = this.userSubject.value;
    if (!user || !user.roles || user.roles.length === 0) {
      return null;
    }
    // ADMIN tem precedência sobre USER.
    return user.roles.includes('ADMIN') ? 'ADMIN' : 'USER';
  }

  getRoles(): UserRole[] {
    return this.userSubject.value?.roles ?? [];
  }

  hasRole(role: UserRole): boolean {
    const user = this.userSubject.value;
    return user ? user.roles.includes(role) : false;
  }

  hasAnyRole(roles: UserRole[]): boolean {
    const user = this.userSubject.value;
    if (!user || !user.roles) {
      return false;
    }
    return roles.some((r) => user.roles!.includes(r));
  }

  /**
   * Tenta extrair o payload de um JWT sem validar a assinatura.
   * Utilizado apenas para leitura de claims (sub, role).
   */
  decodeToken(token: string): JwtPayload | null {
    try {
      const parts = token.split('.');
      if (parts.length !== 3) {
        return null;
      }
      const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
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
}
