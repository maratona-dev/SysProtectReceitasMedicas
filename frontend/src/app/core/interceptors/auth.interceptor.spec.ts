import { Injector, inject, runInInjectionContext } from '@angular/core';
import {
  HttpClient,
  HttpErrorResponse,
  HttpRequest,
  HttpEvent,
  provideHttpClient,
} from '@angular/common/http';
import { of, throwError } from 'rxjs';
import { firstValueFrom } from 'rxjs/operators';

import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../auth/auth.service';

const mockAuth = {
  getToken: vi.fn(() => 'access-token-abc'),
  refresh: vi.fn(() => of({ accessToken: 'novo-token', user: { id: '1', username: 'u', name: 'U', roles: ['USER'] } })),
  logoutSilent: vi.fn(),
};

function makeInjector() {
  return Injector.create({
    providers: [{ provide: AuthService, useValue: mockAuth }],
  });
}

function runInterceptor(req: HttpRequest<unknown>, next: any) {
  return runInInjectionContext(makeInjector(), () =>
    firstValueFrom(authInterceptor(req, next))
  );
}

describe('authInterceptor', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('deve adicionar o token Bearer à requisição da API', async () => {
    const captured: any[] = [];
    const next: any = (req: HttpRequest<unknown>) => {
      captured.push(req);
      return of({} as unknown as HttpEvent<unknown>);
    };

    await runInterceptor(
      new HttpRequest('GET', 'http://localhost:8080/api/v1/pacientes'),
      next
    );

    expect(captured[0].headers.has('Authorization')).toBe(true);
    expect(captured[0].headers.get('Authorization')).toBe('Bearer access-token-abc');
  });

  it('não deve adicionar token para endpoint público de auth', async () => {
    const captured: any[] = [];
    const next: any = (req: HttpRequest<unknown>) => {
      captured.push(req);
      return of({} as unknown as HttpEvent<unknown>);
    };

    await runInterceptor(
      new HttpRequest('POST', 'http://localhost:8080/api/v1/auth/login', { username: 'a', password: 'b' }),
      next
    );

    expect(captured[0].headers.has('Authorization')).toBe(false);
  });

  it('não deve adicionar token para domínio externo', async () => {
    const captured: any[] = [];
    const next: any = (req: HttpRequest<unknown>) => {
      captured.push(req);
      return of({} as unknown as HttpEvent<unknown>);
    };

    await runInterceptor(
      new HttpRequest('GET', 'https://externo.com/api/x'),
      next
    );

    expect(captured[0].headers.has('Authorization')).toBe(false);
  });

  it('deve tentar refresh ao receber 401 e repetir com novo token', async () => {
    let callCount = 0;
    const next: any = (req: HttpRequest<unknown>) => {
      callCount++;
      if (callCount === 1) {
        return throwError(() => new HttpErrorResponse({ status: 401 }));
      }
      return of({ status: 200, body: { ok: true } } as unknown as HttpEvent<unknown>);
    };

    await runInterceptor(
      new HttpRequest('GET', 'http://localhost:8080/api/v1/pacientes'),
      next
    );

    expect(mockAuth.refresh).toHaveBeenCalled();
    expect(next).toHaveBeenCalledTimes(2);
    const secondReq = next.mock.calls[1][0] as HttpRequest<unknown>;
    expect(secondReq.headers.get('Authorization')).toBe('Bearer novo-token');
  });

  it('deve deslogar quando o refresh falha após 401', async () => {
    mockAuth.refresh.mockReturnValueOnce(throwError(() => new HttpErrorResponse({ status: 401 })));
    const next: any = () => throwError(() => new HttpErrorResponse({ status: 401 }));

    await runInterceptor(
      new HttpRequest('GET', 'http://localhost:8080/api/v1/pacientes'),
      next
    ).catch(() => {});

    expect(mockAuth.logoutSilent).toHaveBeenCalled();
  });
});
