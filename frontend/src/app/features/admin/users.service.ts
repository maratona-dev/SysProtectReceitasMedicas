import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { AuthUser, UserRole, UserUnit } from '../../core/models/user.model';

export interface UserCreateRequest {
  username: string;
  password: string;
  fullName: string;
  enabled: boolean;
  roleIds: string[];
  unidadesGestorasIds: string[];
}

export interface UserUpdateRequest {
  fullName: string;
  password?: string;
  enabled: boolean;
  roleIds: string[];
  unidadesGestorasIds: string[];
}

@Injectable({ providedIn: 'root' })
export class UsersService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}${environment.apiPrefix}`;

  listar(): Observable<Page<AuthUser>> {
    const params = new HttpParams().set('page', '0').set('size', '100').set('sort', 'username');
    return this.http.get<Page<AuthUser>>(`${this.base}/usuarios`, { params });
  }

  listarRoles(): Observable<UserRole[]> {
    return this.http.get<UserRole[]>(`${this.base}/roles`);
  }

  listarUnidades(): Observable<Page<UserUnit>> {
    const params = new HttpParams().set('page', '0').set('size', '100').set('ativo', 'true');
    return this.http.get<Page<UserUnit>>(`${this.base}/unidades-gestoras`, { params });
  }

  criar(request: UserCreateRequest): Observable<AuthUser> {
    return this.http.post<AuthUser>(`${this.base}/usuarios`, request);
  }

  atualizar(id: string, request: UserUpdateRequest): Observable<AuthUser> {
    return this.http.put<AuthUser>(`${this.base}/usuarios/${id}`, request);
  }
}
