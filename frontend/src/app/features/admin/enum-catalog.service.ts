import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface EnumOption {
  codigo: string;
  descricao: string;
  valor: number | null;
}

export interface EnumCatalog {
  situacoesAnalise: EnumOption[];
  categoriasFraude: EnumOption[];
  statusProcessamentoReceita: EnumOption[];
  tiposReceita: EnumOption[];
}

@Injectable({ providedIn: 'root' })
export class EnumCatalogService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = `${environment.apiUrl}${environment.apiPrefix}/enums`;

  listar(): Observable<EnumCatalog> {
    return this.http.get<EnumCatalog>(this.endpoint);
  }
}
