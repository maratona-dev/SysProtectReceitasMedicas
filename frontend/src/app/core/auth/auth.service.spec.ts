import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { vi } from 'vitest';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const baseUrl = `${environment.apiUrl}${environment.apiPrefix}`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [
        AuthService,
        { provide: Router, useValue: { navigate: vi.fn() } },
      ],
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    service.logout();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should start unauthenticated', () => {
    expect(service.isAuthenticated()).toBe(false);
    expect(service.isUnauthenticated()).toBe(true);
    expect(service.getAccessToken()).toBeNull();
  });

  const makeToken = (username: string, role: string): string => {
    const header = btoa(JSON.stringify({ alg: 'none', typ: 'JWT' }));
    const payload = btoa(
      JSON.stringify({ sub: username, role, exp: Math.floor(Date.now() / 1000) + 900 })
    );
    return `${header}.${payload}.signature`;
  };

  it('should require MFA setup before storing an access token', async () => {
    const loginPromise = service.login({
      username: 'admin',
      password: 'Admin@123',
    });

    const req = httpMock.expectOne(`${baseUrl}/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ username: 'admin', password: 'Admin@123' });
    req.flush({
      stage: 'MFA_SETUP_REQUIRED',
      challengeToken: 'setup-challenge',
      totpSecret: 'secret',
      otpauthUri: 'otpauth://totp/SysProtect%3Aadmin',
    });

    const response = await loginPromise;
    expect(response.stage).toBe('MFA_SETUP_REQUIRED');
    expect(service.isAuthenticated()).toBe(false);
    expect(service.getAccessToken()).toBeNull();
  });

  it('should store an access token only after MFA verification', async () => {
    const accessToken = makeToken('admin', 'ADMIN');
    const loginPromise = service.login({ username: 'admin', password: 'Admin@123' });
    const loginRequest = httpMock.expectOne(`${baseUrl}/auth/login`);
    loginRequest.flush({
      stage: 'MFA_SETUP_REQUIRED',
      challengeToken: 'setup-challenge',
      totpSecret: 'secret',
      otpauthUri: 'otpauth://totp/SysProtect%3Aadmin',
    });
    await loginPromise;

    const verificationPromise = service.completeMfa({
      challengeToken: 'setup-challenge',
      code: '123456',
    });
    const verificationRequest = httpMock.expectOne(`${baseUrl}/auth/mfa/verify`);
    expect(verificationRequest.request.method).toBe('POST');
    expect(verificationRequest.request.body).toEqual({
      challengeToken: 'setup-challenge',
      code: '123456',
    });
    const mockResponse = {
      stage: 'AUTHENTICATED',
      accessToken,
      tokenType: 'Bearer',
      expiresIn: 900,
      username: 'admin',
      role: 'ADMIN',
    };
    verificationRequest.flush(mockResponse);
    await verificationPromise;

    expect(service.isAuthenticated()).toBe(true);
    expect(service.getAccessToken()).toBe(accessToken);
    const user = service.getCurrentUser();
    expect(user?.username).toBe('admin');
  });

  it('should handle login error', async () => {
    const loginPromise = service.login({
      username: 'admin',
      password: 'wrong',
    });

    const req = httpMock.expectOne(`${baseUrl}/auth/login`);
    req.flush({ message: 'Credenciais inválidas' }, { status: 401, statusText: 'Unauthorized' });

    await expect(loginPromise).rejects.toThrow();
    expect(service.isAuthenticated()).toBe(false);
    expect(service.error()).toBeTruthy();
  });

  it('should logout and clear token', async () => {
    const accessToken = makeToken('admin', 'ADMIN');
    const loginPromise = service.login({ username: 'admin', password: 'Admin@123' });
    const loginRequest = httpMock.expectOne(`${baseUrl}/auth/login`);
    loginRequest.flush({
      stage: 'MFA_REQUIRED',
      challengeToken: 'login-challenge',
    });
    await loginPromise;

    const verificationPromise = service.completeMfa({
      challengeToken: 'login-challenge',
      code: '123456',
    });
    const verificationRequest = httpMock.expectOne(`${baseUrl}/auth/mfa/verify`);
    const mockResponse = {
      stage: 'AUTHENTICATED',
      accessToken,
      tokenType: 'Bearer',
      expiresIn: 900,
      username: 'admin',
      role: 'ADMIN',
    };
    verificationRequest.flush(mockResponse);
    await verificationPromise;

    expect(service.isAuthenticated()).toBe(true);

    service.logout();
    expect(service.isAuthenticated()).toBe(false);
    expect(service.getAccessToken()).toBeNull();
    expect(service.getCurrentUser()).toBeNull();
  });

  it('should report hasRole correctly', async () => {
    const accessToken = makeToken('admin', 'ADMIN');
    const loginPromise = service.login({ username: 'admin', password: 'Admin@123' });
    const loginRequest = httpMock.expectOne(`${baseUrl}/auth/login`);
    loginRequest.flush({ stage: 'MFA_REQUIRED', challengeToken: 'login-challenge' });
    await loginPromise;

    const verificationPromise = service.completeMfa({
      challengeToken: 'login-challenge',
      code: '123456',
    });
    const verificationRequest = httpMock.expectOne(`${baseUrl}/auth/mfa/verify`);
    const mockResponse = {
      stage: 'AUTHENTICATED',
      accessToken,
      tokenType: 'Bearer',
      expiresIn: 900,
      username: 'admin',
      role: 'ADMIN',
    };
    verificationRequest.flush(mockResponse);
    await verificationPromise;

    expect(service.hasRole('ADMIN')).toBe(true);
    expect(service.hasRole('USER')).toBe(false);
  });

  it('should recognize backend roles with the ROLE_ prefix', async () => {
    const accessToken = makeToken('admin', 'ROLE_ADMIN');
    const loginPromise = service.login({ username: 'admin', password: 'pass' });
    const req = httpMock.expectOne(`${baseUrl}/auth/login`);
    req.flush({ stage: 'MFA_REQUIRED', challengeToken: 'login-challenge' });
    await loginPromise;
    const verificationPromise = service.completeMfa({
      challengeToken: 'login-challenge',
      code: '123456',
    });
    const verificationRequest = httpMock.expectOne(`${baseUrl}/auth/mfa/verify`);
    verificationRequest.flush({
      stage: 'AUTHENTICATED',
      accessToken,
      tokenType: 'Bearer',
      expiresIn: 900,
    });
    await verificationPromise;

    expect(service.hasRole('ADMIN')).toBe(true);
    expect(service.hasRole('ROLE_ADMIN')).toBe(true);
  });

  it('should expose an error signal on server failure', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    const loginPromise = service.login({ username: 'x', password: 'y' });
    const req = httpMock.expectOne(`${baseUrl}/auth/login`);
    req.flush({ message: 'fail' }, { status: 500, statusText: 'Server Error' });
    await expect(loginPromise).rejects.toThrow();
    expect(service.isAuthenticated()).toBe(false);
    expect(service.error()).toBeTruthy();
  });

  it('should expose an error signal on login failure', async () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    const loginPromise = service.login({ username: 'x', password: 'y' });
    const req = httpMock.expectOne(`${baseUrl}/auth/login`);
    req.flush({ message: 'fail' }, { status: 500, statusText: 'Server Error' });
    await expect(loginPromise).rejects.toThrow();
    expect(service.error()).toBeTruthy();
  });
});
