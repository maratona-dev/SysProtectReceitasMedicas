import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { AuditLog, AuditService } from './audit.service';

@Component({
  selector: 'app-audit-page',
  imports: [CommonModule, DatePipe, FormsModule],
  template: `
    <main class="container-fluid py-3">
      <header class="mb-4">
        <h1 class="h3 mb-1">Auditoria</h1>
        <p class="text-secondary mb-0">Histórico de operações de escrita registradas pela API. Corpos e dados pessoais não são armazenados.</p>
      </header>

      <form class="card card-body mb-3" (ngSubmit)="buscar()">
        <div class="row g-3 align-items-end">
          <div class="col-12 col-md-5">
            <label class="form-label" for="actorFilter">Usuário</label>
            <input id="actorFilter" class="form-control" name="actor" [(ngModel)]="actor">
          </div>
          <div class="col-12 col-md-3">
            <label class="form-label" for="methodFilter">Operação</label>
            <select id="methodFilter" class="form-select" name="method" [(ngModel)]="method">
              <option value="">Todas</option>
              <option value="POST">POST</option>
              <option value="PUT">PUT</option>
              <option value="PATCH">PATCH</option>
              <option value="DELETE">DELETE</option>
            </select>
          </div>
          <div class="col-12 col-md-2">
            <button type="submit" class="btn btn-primary w-100" [disabled]="loading()">Filtrar</button>
          </div>
        </div>
      </form>

      @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }
      @if (loading()) {
        <div class="alert alert-info">Carregando auditoria…</div>
      } @else {
        <div class="card table-responsive">
          <table class="table table-striped table-hover align-middle mb-0">
            <thead><tr><th>Data</th><th>Usuário</th><th>Método</th><th>Recurso</th><th>Status</th></tr></thead>
            <tbody>
              @for (event of events(); track event.id) {
                <tr>
                  <td>{{ event.createdAt | date:'medium' }}</td>
                  <td>{{ event.actorUsername }}</td>
                  <td><span class="badge text-bg-secondary">{{ event.httpMethod }}</span></td>
                  <td class="font-monospace">{{ event.requestPath }}</td>
                  <td>{{ event.responseStatus }}</td>
                </tr>
              } @empty {
                <tr><td class="text-center text-secondary py-4" colspan="5">Nenhum evento encontrado.</td></tr>
              }
            </tbody>
          </table>
        </div>
      }
    </main>
  `,
})
export class AuditPageComponent implements OnInit {
  private readonly service = inject(AuditService);
  protected readonly events = signal<AuditLog[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal('');
  protected actor = '';
  protected method = '';

  async ngOnInit(): Promise<void> {
    await this.buscar();
  }

  protected async buscar(): Promise<void> {
    this.loading.set(true);
    this.error.set('');
    try {
      const page = await firstValueFrom(this.service.listar({
        actor: this.actor.trim() || undefined,
        method: this.method || undefined,
      }));
      this.events.set(page.content);
    } catch (error: unknown) {
      this.error.set(readError(error, 'Não foi possível carregar o histórico de auditoria.'));
    } finally {
      this.loading.set(false);
    }
  }
}

function readError(error: unknown, fallback: string): string {
  if (typeof error !== 'object' || error === null) return fallback;
  if ('message' in error && typeof error.message === 'string' && error.message.trim()) {
    return error.message;
  }
  if ('error' in error) {
    const body = error.error;
    if (typeof body === 'object' && body !== null
      && 'message' in body
      && typeof body.message === 'string'
      && body.message.trim()) {
      return body.message;
    }
  }
  return fallback;
}
