import { Injector, inject, runInInjectionContext } from '@angular/core';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { firstValueFrom } from 'rxjs/operators';

import { authGuard } from './auth.guard';
import { noAuthGuard } from './no-auth.guard';
import { AuthService } from '../auth/auth.service';

function makeAuthService(authenticated: boolean, token: string | null) {
  return {
    initializing$: of(false),
    isAuthenticated$: of(authenticated),
    getToken: vi.fn(() => token),
  } as unknown as AuthService;
}

function makeInjector(authenticated: boolean, token: string | null) {
  const parseUrl = vi.fn((url: string) => ({ url }));
  return Injector.create({
    providers: [
      { provide: AuthService, useValue: makeAuthService(authenticated, token) },
      { provide: Router, useValue: { parseUrl } },
    ],
  });
}

describe('authGuard', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('deve permitir quando autenticado', async () => {
    const injector = makeInjector(true, 'tok');
    const result = await firstValueFrom(
      runInInjectionContext(injector, () => authGuard())
    );
    expect(result).toBe(true);
  });

  it('deve redirecionar ao login quando não autenticado', async () => {
    const injector = makeInjector(false, null);
    const result = await firstValueFrom(
      runInInjectionContext(injector, () => authGuard())
    );
    expect((result as any).url).toBe('/login');
  });
});

describe('noAuthGuard', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('deve redirecionar ao dashboard quando já autenticado', async () => {
    const injector = makeInjector(true, 'tok');
    const result = await firstValueFrom(
      runInInjectionContext(injector, () => noAuthGuard())
    );
    expect((result as any).url).toBe('/dashboard');
  });

  it('deve permitir quando não autenticado', async () => {
    const injector = makeInjector(false, null);
    const result = await firstValueFrom(
      runInInjectionContext(injector, () => noAuthGuard())
    );
    expect(result).toBe(true);
  });
});
