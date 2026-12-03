import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';

export interface AuditLog {
  id: string;
  actorUsername: string;
  httpMethod: string;
  requestPath: string;
  responseStatus: number;
  createdAt: string;
}

@Injectable({ providedIn: 'root' })
export class AuditService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = `${environment.apiUrl}${environment.apiPrefix}/auditoria`;

  listar(filters: { actor?: string; method?: string; page?: number }): Observable<Page<AuditLog>> {
    let params = new HttpParams()
      .set('page', String(filters.page ?? 0))
      .set('size', '100')
      .set('sort', 'createdAt,desc');
    if (filters.actor) params = params.set('actor', filters.actor);
    if (filters.method) params = params.set('method', filters.method);
    return this.http.get<Page<AuditLog>>(this.endpoint, { params });
  }
}
