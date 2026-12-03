import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController,
} from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';
import {
  HttpClient,
  HTTP_INTERCEPTORS,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
  HttpEvent,
} from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable } from 'rxjs';
import { vi } from 'vitest';
import { errorInterceptor } from './error.interceptor';
import { AuthService } from '../auth/auth.service';

/**
 * Wrapper de classe para adaptar o HttpInterceptorFn (funcional)
 * ao token HTTP_INTERCEPTORS (que espera classes no TestBed).
 */
class ErrorInterceptorWrapper implements HttpInterceptor {
  intercept(
    req: HttpRequest<unknown>,
    next: HttpHandler
  ): Observable<HttpEvent<unknown>> {
    return errorInterceptor(req, (r: HttpRequest<unknown>) =>
      next.handle(r)
    ) as Observable<HttpEvent<unknown>>;
  }
}

describe('errorInterceptor', () => {
  let httpMock: HttpTestingController;
  let http: HttpClient;
  let router: Router;
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule],
      providers: [
        { provide: HTTP_INTERCEPTORS, useClass: ErrorInterceptorWrapper, multi: true },
        { provide: AuthService, useValue: { logout: vi.fn() } },
      ],
    });

    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    router = TestBed.inject(Router);
    authService = TestBed.inject(AuthService);
  });

  afterEach(() => {
    httpMock.verify();
    vi.restoreAllMocks();
  });

  it('should map backend ErroResponseDto fields to ApiError contract', () => {
    const backendError = {
      status: 400,
      erro: 'Erro de validação',
      mensagem: 'O campo X é obrigatório',
      dataHora: '2024-01-15T10:30:00Z',
    };

    let capturedError: any = null;

    http.get('/api/test').subscribe({
      error: (err) => {
        capturedError = err;
      },
    });

    const req = httpMock.expectOne('/api/test');
    req.flush(backendError, { status: 400, statusText: 'Bad Request' });

    expect(capturedError.status).toBe(400);
    expect(capturedError.error).toBe('Erro de validação');
    expect(capturedError.message).toBe('O campo X é obrigatório');
    expect(capturedError.timestamp).toBe('2024-01-15T10:30:00Z');
  });

  it('should fall back to statusText when body lacks error/mensagem', () => {
    let capturedError: any = null;

    http.get('/api/test').subscribe({
      error: (err) => {
        capturedError = err;
      },
    });

    const req = httpMock.expectOne('/api/test');
    req.flush(null, { status: 500, statusText: 'Internal Server Error' });

    expect(capturedError.status).toBe(500);
    expect(capturedError.error).toBe('Erro interno do servidor');
    expect(capturedError.message).toBe('Erro ao processar a requisição');
    expect(capturedError.timestamp).toMatch(/\d{4}-\d{2}-\d{2}T/);
  });

  it('should handle network error (status 0)', () => {
    let capturedError: any = null;

    http.get('/api/test').subscribe({
      error: (err) => {
        capturedError = err;
      },
    });

    const req = httpMock.expectOne('/api/test');
    req.error(new ProgressEvent('timeout'), { status: 0, statusText: 'Unknown' });

    expect(capturedError.status).toBe(0);
  });

  it('should call authService.logout on 401 (non-login endpoint)', () => {
    const logoutSpy = vi.spyOn(authService, 'logout');

    http.get('/api/test').subscribe({
      error: () => {},
    });

    const req = httpMock.expectOne('/api/test');
    req.flush(
      {
        status: 401,
        erro: 'Não autorizado',
        mensagem: 'Token expirado',
        dataHora: '2024-01-15T10:30:00Z',
      },
      { status: 401, statusText: 'Unauthorized' }
    );

    expect(logoutSpy).toHaveBeenCalled();
  });

  it('should NOT call authService.logout on 401 for login endpoint', () => {
    const logoutSpy = vi.spyOn(authService, 'logout');

    http.post('/api/v1/auth/login', {}).subscribe({
      error: () => {},
    });

    const req = httpMock.expectOne('/api/v1/auth/login');
    req.flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(logoutSpy).not.toHaveBeenCalled();
  });

  it('should navigate to /403 on 403 (non-login endpoint)', () => {
    const navigateSpy = vi.spyOn(router, 'navigate');

    http.get('/api/test').subscribe({
      error: () => {},
    });

    const req = httpMock.expectOne('/api/test');
    req.flush(
      {
        status: 403,
        erro: 'Acesso negado',
        mensagem: 'Proibido',
        dataHora: '2024-01-15T10:30:00Z',
      },
      { status: 403, statusText: 'Forbidden' }
    );

    expect(navigateSpy).toHaveBeenCalledWith(['/403']);
  });

  it('should navigate to /404 on 404 for non-API route', () => {
    const navigateSpy = vi.spyOn(router, 'navigate');

    http.get('/alguma-rota-nao-api').subscribe({
      error: () => {},
    });

    const req = httpMock.expectOne('/alguma-rota-nao-api');
    req.flush(null, { status: 404, statusText: 'Not Found' });

    expect(navigateSpy).toHaveBeenCalledWith(['/404']);
  });

  it('should NOT navigate to /404 on 404 for API route', () => {
    const navigateSpy = vi.spyOn(router, 'navigate');

    http.get('/api/inexistente').subscribe({
      error: () => {},
    });

    const req = httpMock.expectOne('/api/inexistente');
    req.flush(null, { status: 404, statusText: 'Not Found' });

    expect(navigateSpy).not.toHaveBeenCalled();
  });
});
