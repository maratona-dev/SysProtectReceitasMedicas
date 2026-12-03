import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { AuthUser, UserRole, UserUnit } from '../../core/models/user.model';
import { UsersService } from './users.service';

interface UserDraft {
  username: string;
  fullName: string;
  password: string;
  enabled: boolean;
  roleIds: string[];
  unidadesGestorasIds: string[];
}

@Component({
  selector: 'app-users-page',
  imports: [CommonModule, FormsModule],
  template: `
    <main class="container-fluid py-3">
      <header class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 class="h3 mb-1">Usuários</h1>
          <p class="text-secondary mb-0">Gerencie perfis e unidades. Contas são desativadas, não excluídas.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="novo()">Novo usuário</button>
      </header>

      @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }
      @if (loading()) {
        <div class="alert alert-info">Carregando usuários…</div>
      } @else {
        <div class="card table-responsive">
          <table class="table table-striped table-hover align-middle mb-0">
            <thead><tr><th>Usuário</th><th>Nome</th><th>Perfis</th><th>Unidades</th><th>Status</th><th></th></tr></thead>
            <tbody>
              @for (user of users(); track user.id) {
                <tr>
                  <td>{{ user.username }}</td>
                  <td>{{ user.fullName }}</td>
                  <td>{{ roleNames(user.roles) }}</td>
                  <td>{{ unitNames(user.unidadesGestoras) }}</td>
                  <td><span class="badge" [class.text-bg-success]="user.enabled" [class.text-bg-secondary]="!user.enabled">
                    {{ user.enabled ? 'Ativo' : 'Desativado' }}
                  </span></td>
                  <td><button class="btn btn-sm btn-outline-primary" (click)="editar(user)">Editar</button></td>
                </tr>
              } @empty {
                <tr><td class="text-center text-secondary py-4" colspan="6">Nenhum usuário cadastrado.</td></tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (editing()) {
        <section class="card mt-4">
          <div class="card-header d-flex justify-content-between align-items-center">
            <h2 class="h5 mb-0">{{ editingId() ? 'Editar usuário' : 'Novo usuário' }}</h2>
            <button type="button" class="btn-close" aria-label="Fechar" (click)="cancelar()"></button>
          </div>
          <form class="card-body" (ngSubmit)="salvar()">
            <div class="row g-3">
              <div class="col-12 col-md-6">
                <label class="form-label" for="username">Nome de acesso</label>
                <input id="username" class="form-control" name="username" [ngModel]="draft().username"
                  (ngModelChange)="setField('username', $event)" [disabled]="!!editingId()" required>
              </div>
              <div class="col-12 col-md-6">
                <label class="form-label" for="fullName">Nome completo</label>
                <input id="fullName" class="form-control" name="fullName" [ngModel]="draft().fullName"
                  (ngModelChange)="setField('fullName', $event)" required>
              </div>
              <div class="col-12 col-md-6">
                <label class="form-label" for="password">{{ editingId() ? 'Nova senha (opcional)' : 'Senha' }}</label>
                <input id="password" class="form-control" type="password" name="password"
                  [ngModel]="draft().password" (ngModelChange)="setField('password', $event)"
                  [required]="!editingId()" minlength="8" autocomplete="new-password">
              </div>
              <div class="col-12 col-md-6 d-flex align-items-end">
                <label class="form-check">
                  <input class="form-check-input" type="checkbox" name="enabled" [ngModel]="draft().enabled"
                    (ngModelChange)="setEnabled($event)">
                  <span class="form-check-label">Conta ativa</span>
                </label>
              </div>
              <div class="col-12 col-md-6">
                <fieldset>
                  <legend class="fs-6">Perfis</legend>
                  @for (role of roles(); track role.id) {
                    <label class="form-check">
                      <input class="form-check-input" type="checkbox" [checked]="draft().roleIds.includes(role.id)"
                        (change)="toggleRole(role.id, $event)">
                      <span class="form-check-label">{{ roleLabel(role.name) }}</span>
                    </label>
                  }
                </fieldset>
              </div>
              <div class="col-12 col-md-6">
                <fieldset>
                  <legend class="fs-6">Unidades gestoras</legend>
                  @for (unit of units(); track unit.id) {
                    <label class="form-check">
                      <input class="form-check-input" type="checkbox" [checked]="draft().unidadesGestorasIds.includes(unit.id)"
                        (change)="toggleUnit(unit.id, $event)">
                      <span class="form-check-label">{{ unit.nome }}</span>
                    </label>
                  }
                </fieldset>
              </div>
            </div>
            <div class="d-flex justify-content-end gap-2 mt-4">
              <button type="button" class="btn btn-outline-secondary" (click)="cancelar()">Cancelar</button>
              <button type="submit" class="btn btn-primary" [disabled]="saving()">
                {{ saving() ? 'Salvando…' : 'Salvar' }}
              </button>
            </div>
          </form>
        </section>
      }
    </main>
  `,
})
export class UsersPageComponent implements OnInit {
  private readonly service = inject(UsersService);
  protected readonly users = signal<AuthUser[]>([]);
  protected readonly roles = signal<UserRole[]>([]);
  protected readonly units = signal<UserUnit[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly editing = signal(false);
  protected readonly editingId = signal<string | null>(null);
  protected readonly draft = signal<UserDraft>(emptyDraft());

  async ngOnInit(): Promise<void> {
    await this.load();
  }

  protected roleNames(values: UserRole[]): string {
    return values.map((value) => this.roleLabel(value.name)).join(', ');
  }

  protected unitNames(values: UserUnit[]): string {
    return values.map((value) => value.nome).join(', ');
  }

  protected roleLabel(value: string): string {
    return value === 'ROLE_ADMIN' ? 'Administrador' : value === 'ROLE_USER' ? 'Usuário' : value;
  }

  protected novo(): void {
    this.editingId.set(null);
    this.draft.set(emptyDraft());
    this.error.set('');
    this.editing.set(true);
  }

  protected editar(user: AuthUser): void {
    this.editingId.set(user.id);
    this.draft.set({
      username: user.username,
      fullName: user.fullName,
      password: '',
      enabled: user.enabled,
      roleIds: user.roles.map((role) => role.id),
      unidadesGestorasIds: user.unidadesGestoras.map((unit) => unit.id),
    });
    this.error.set('');
    this.editing.set(true);
  }

  protected setField(field: 'username' | 'fullName' | 'password', value: string): void {
    this.draft.update((draft) => ({ ...draft, [field]: value }));
  }

  protected setEnabled(enabled: boolean): void {
    this.draft.update((draft) => ({ ...draft, enabled }));
  }

  protected toggleRole(id: string, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    this.draft.update((draft) => ({
      ...draft,
      roleIds: checked ? [...draft.roleIds, id] : draft.roleIds.filter((value) => value !== id),
    }));
  }

  protected toggleUnit(id: string, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    this.draft.update((draft) => ({
      ...draft,
      unidadesGestorasIds: checked
        ? [...draft.unidadesGestorasIds, id]
        : draft.unidadesGestorasIds.filter((value) => value !== id),
    }));
  }

  protected cancelar(): void {
    this.editing.set(false);
    this.editingId.set(null);
    this.error.set('');
  }

  protected async salvar(): Promise<void> {
    const value = this.draft();
    if (!value.fullName.trim() || (!this.editingId() && (!value.username.trim() || value.password.length < 8))) {
      this.error.set('Informe nome, usuário e senha com pelo menos 8 caracteres.');
      return;
    }
    if (!value.roleIds.length) {
      this.error.set('Selecione pelo menos um perfil para o usuário.');
      return;
    }

    this.saving.set(true);
    this.error.set('');
    try {
      const id = this.editingId();
      if (id) {
        await firstValueFrom(this.service.atualizar(id, {
          fullName: value.fullName.trim(),
          ...(value.password.trim() ? { password: value.password } : {}),
          enabled: value.enabled,
          roleIds: value.roleIds,
          unidadesGestorasIds: value.unidadesGestorasIds,
        }));
      } else {
        await firstValueFrom(this.service.criar({
          username: value.username.trim(),
          password: value.password,
          fullName: value.fullName.trim(),
          enabled: value.enabled,
          roleIds: value.roleIds,
          unidadesGestorasIds: value.unidadesGestorasIds,
        }));
      }
      this.cancelar();
      await this.load();
    } catch (error: unknown) {
      this.error.set(readError(error, 'Não foi possível salvar o usuário.'));
    } finally {
      this.saving.set(false);
    }
  }

  private async load(): Promise<void> {
    this.loading.set(true);
    this.error.set('');
    try {
      const [users, roles, units] = await Promise.all([
        firstValueFrom(this.service.listar()),
        firstValueFrom(this.service.listarRoles()),
        firstValueFrom(this.service.listarUnidades()),
      ]);
      this.users.set(users.content);
      this.roles.set(roles);
      this.units.set(units.content);
    } catch (error: unknown) {
      this.error.set(readError(error, 'Não foi possível carregar os dados de administração.'));
    } finally {
      this.loading.set(false);
    }
  }
}

function emptyDraft(): UserDraft {
  return {
    username: '',
    fullName: '',
    password: '',
    enabled: true,
    roleIds: [],
    unidadesGestorasIds: [],
  };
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
