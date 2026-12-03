import { vi } from 'vitest';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { of, throwError } from 'rxjs';

import { AuthService } from './auth.service';
import { User } from '../models/user.model';

const mockHttp = {
  post: vi.fn(),
  get: vi.fn(),
};

function makeService() {
  return new AuthService(mockHttp as unknown as HttpClient);
}

describe('AuthService', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('login', () => {
    it('deve autenticar com credenciais válidas e armazenar token e usuário', () => {
      const userDto = {
        id: 'uuid-1',
        username: 'admin',
        name: 'Administrador',
        roles: ['ADMIN', 'USER'],
      };
      const response = {
        accessToken: 'access-token-123',
        tokenType: 'Bearer',
        expiresIn: 900,
        user: userDto,
      };
      mockHttp.post.mockReturnValue(of(response));

      const service = makeService();
      service.login({ username: 'admin', password: '123456' }).subscribe((res) => {
        expect(res.accessToken).toBe('access-token-123');
        expect(res.user).toBeDefined();
        expect(res.user.roles).toEqual(['ADMIN', 'USER']);
      });

      expect(service.getToken()).toBe('access-token-123');
      expect(service.getUser()?.username).toBe('admin');
      expect(service.isAuthenticated()).toBe(true);
      expect(service.hasRole('ADMIN')).toBe(true);
      expect(service.hasRole('USER')).toBe(true);
      expect(mockHttp.post).toHaveBeenCalledWith(
        'http://localhost:8080/api/v1/auth/login',
        { username: 'admin', password: '123456' },
        { withCredentials: true }
      );
    });

    it('deve retornar erro para credenciais inválidas', () => {
      const error = new HttpErrorResponse({ status: 401, error: { message: 'invalid' } });
      mockHttp.post.mockReturnValue(throwError(() => error));

      const service = makeService();
      service.login({ username: 'admin', password: 'errada' }).subscribe({
        next: () => fail('não deveria ter sucesso'),
        error: (err) => {
          expect(err.status).toBe(401);
          expect(service.isAuthenticated()).toBe(false);
          expect(service.getToken()).toBeNull();
        },
      });
    });
  });

  describe('refresh', () => {
    it('deve renovar o access token e atualizar o usuário', () => {
      const userDto = {
        id: 'uuid-1',
        username: 'admin',
        name: 'Administrador',
        roles: ['ADMIN'],
      };
      const response = {
        accessToken: 'novo-access-token',
        tokenType: 'Bearer',
        expiresIn: 900,
        user: userDto,
      };
      mockHttp.post.mockReturnValue(of(response));

      const service = makeService();
      service.refresh().subscribe((res) => {
        expect(res.accessToken).toBe('novo-access-token');
        expect(service.getToken()).toBe('novo-access-token');
      });

      expect(mockHttp.post).toHaveBeenCalledWith(
        'http://localhost:8080/api/v1/auth/refresh',
        {},
        { withCredentials: true }
      );
    });

    it('deve deslogar quando o refresh falha', () => {
      const error = new HttpErrorResponse({ status: 401, error: {} });
      mockHttp.post.mockReturnValue(throwError(() => error));

      const service = makeService();
      service.tokenSubject.next('token-antigo');
      service.userSubject.next({ id: '1', username: 'x', name: 'X', roles: ['USER'] } as User);

      service.refresh().subscribe({
        next: () => fail('não deveria renovar'),
        error: () => {
          expect(service.isAuthenticated()).toBe(false);
          expect(service.getToken()).toBeNull();
        },
      });
    });
  });

  describe('logout', () => {
    it('deve chamar o backend e limpar o estado', () => {
      mockHttp.post.mockReturnValue(of({}));
      const service = makeService();
      service.tokenSubject.next('token');
      service.userSubject.next({ id: '1', username: 'x', name: 'X', roles: ['USER'] } as User);

      service.logout().subscribe(() => {
        expect(service.isAuthenticated()).toBe(false);
        expect(service.getToken()).toBeNull();
        expect(mockHttp.post).toHaveBeenCalledWith(
          'http://localhost:8080/api/v1/auth/logout',
          {},
          { withCredentials: true }
        );
      });
    });
  });

  describe('getCurrentUser', () => {
    it('deve buscar o usuário autenticado', () => {
      const userDto = {
        id: 'uuid-1',
        username: 'user',
        name: 'Usuario Comum',
        roles: ['USER'],
      };
      mockHttp.get.mockReturnValue(of(userDto));

      const service = makeService();
      service.getCurrentUser().subscribe((user) => {
        expect(user).toBeDefined();
        expect(user.username).toBe('user');
        expect(user.roles).toEqual(['USER']);
      });

      expect(mockHttp.get).toHaveBeenCalledWith('http://localhost:8080/api/v1/auth/me');
    });
  });

  describe('perfis', () => {
    it('hasAnyRole deve retornar true se o usuário tiver alguma das roles', () => {
      const service = makeService();
      service.userSubject.next({ id: '1', username: 'x', name: 'X', roles: ['ADMIN', 'USER'] } as User);
      expect(service.hasAnyRole(['ADMIN'])).toBe(true);
      expect(service.hasAnyRole(['USER'])).toBe(true);
      expect(service.hasAnyRole(['SUPER'])).toBe(false);
    });

    it('getRole deve retornar ADMIN com precedência', () => {
      const service = makeService();
      service.userSubject.next({ id: '1', username: 'x', name: 'X', roles: ['USER', 'ADMIN'] } as User);
      expect(service.getRole()).toBe('ADMIN');
    });
  });
});
