import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth/auth.service';
import { ToastService } from '../../shared/services/toast.service';
import { InputComponent } from '../../shared/components/input/input.component';
import { AlertComponent } from '../../shared/components/alert/alert.component';

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule, InputComponent, AlertComponent],
  template: `
    <div class="login">
      <div class="login__card">
        <div class="login__brand">
          <span class="brand__mark">SP</span>
          <div>
            <div class="brand__name">SysProtect</div>
            <div class="brand__subtitle">Receitas Médicas</div>
          </div>
        </div>

        <h1 class="login__title">Acesso ao sistema</h1>
        <p class="login__subtitle">Acesse sua conta para enviar e acompanhar receitas médicas.</p>

        <app-alert *ngIf="error()" variant="error" [closable]="false">
          {{ error() }}
        </app-alert>

        <form class="login__form" (ngSubmit)="onSubmit()">
          <app-input
            label="Usuário"
            placeholder="Digite seu usuário"
            [(value)]="username"
            [required]="true"
          ></app-input>

          <app-input
            label="Senha"
            type="password"
            placeholder="Digite sua senha"
            [(value)]="password"
            [required]="true"
          ></app-input>

          <button
            class="login__submit btn btn-primary"
            type="submit"
            [disabled]="authenticating() || !formValid()"
          >
            {{ authenticating() ? 'Autenticando...' : 'Entrar' }}
          </button>
        </form>

        <p class="login__note">
          A autenticação usa a conta cadastrada no SysProtect. Seu perfil define as funções disponíveis.
        </p>
      </div>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
        min-height: 100vh;
        background: var(--color-primary);
        display: flex;
        align-items: center;
        justify-content: center;
      }
      .login {
        width: 100%;
        padding: var(--space-6);
        display: flex;
        justify-content: center;
      }
      .login__card {
        width: 100%;
        max-width: 400px;
        background: var(--color-white);
        border-radius: var(--border-radius-lg);
        padding: var(--space-8);
        box-shadow: var(--shadow-md);
      }
      .login__brand {
        display: flex;
        align-items: center;
        gap: var(--space-3);
        margin-bottom: var(--space-6);
      }
      .brand__mark {
        width: 40px;
        height: 40px;
        background: var(--color-primary);
        color: var(--color-white);
        border-radius: var(--border-radius-md);
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: var(--font-weight-bold);
        font-size: 1.5rem;
      }
      .brand__name {
        font-weight: var(--font-weight-bold);
        font-size: var(--font-size-xl);
        color: var(--color-primary);
      }
      .brand__subtitle {
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
      }
      .login__title {
        font-size: var(--font-size-2xl);
        margin: 0 0 var(--space-2) 0;
      }
      .login__subtitle {
        margin: 0 0 var(--space-6) 0;
        color: var(--color-gray-500);
        font-size: var(--font-size-sm);
      }
      .login__form {
        display: flex;
        flex-direction: column;
        gap: var(--space-4);
      }
      .login__submit {
        margin-top: var(--space-2);
      }
      .login__note {
        margin: var(--space-6) 0 0;
        font-size: var(--font-size-xs);
        color: var(--color-gray-500);
        text-align: center;
        border-top: 1px solid var(--color-gray-100);
        padding-top: var(--space-4);
      }
    `,
  ],
})
export class LoginPageComponent {
  readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  username = '';
  password = '';
  error = signal<string>('');

  protected authenticating(): boolean {
    return this.authService.status() === 'authenticating';
  }

  protected formValid(): boolean {
    return Boolean(this.username && this.password);
  }

  async onSubmit(): Promise<void> {
    this.error.set('');
    try {
      await this.authService.login({ username: this.username, password: this.password });
      this.toast.success('Bem-vindo', 'Sessão iniciada com sucesso.');
      this.router.navigate([this.authService.hasRole('ADMIN') ? '/dashboard' : '/ocr']);
    } catch (err: unknown) {
      const apiError = err as { message?: string };
      this.error.set(apiError?.message || 'Falha ao autenticar. Verifique usuário e senha.');
      this.toast.error('Erro de autenticação', this.error());
    }
  }

}
