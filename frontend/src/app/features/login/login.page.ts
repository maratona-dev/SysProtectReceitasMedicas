import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../core/auth/auth.service';
import { ToastService } from '../../shared/services/toast.service';
import { ButtonComponent } from '../../shared/components/button/button.component';
import { InputComponent } from '../../shared/components/input/input.component';
import { AlertComponent } from '../../shared/components/alert/alert.component';

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule, ButtonComponent, InputComponent, AlertComponent],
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
        <p class="login__subtitle">
          Autentique-se para gerenciar e analisar receitas médicas.
        </p>

        <app-alert *ngIf="error()" variant="error" [closable]="false">
          {{ error() }}
        </app-alert>

        <!-- Formulário de login real (depende de endpoint backend /api/v1/auth/login) -->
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
            app-button
            variant="primary"
            type="submit"
            [disabled]="authenticating() || !formValid()"
            class="login__submit"
          >
            {{ authenticating() ? 'Autenticando...' : 'Entrar' }}
          </button>
        </form>

        <p class="login__help">
          Usuários padrão do backend: <strong>admin</strong> / <strong>Admin@123</strong>
          ou <strong>user</strong> / <strong>Admin@123</strong>
        </p>

        <!-- Modo de desenvolvimento (atalho para testar a interface sem backend) -->
        <div class="login__dev">
          <h3 class="login__dev-title">🔧 Modo de desenvolvimento</h3>
          <p class="login__dev-message">
            Para testar as telas sem depender do backend, clique em um dos atalhos
            abaixo. Isso cria uma sessão simulada em memória (não chama a API):
          </p>
          <div class="login__dev-buttons">
            <button
              app-button
              variant="primary"
              size="lg"
              (click)="enterDev('admin', 'ADMIN')"
              class="login__dev-btn--admin"
            >
              Entrar como admin (acesso total)
            </button>
            <button
              app-button
              variant="outline"
              size="lg"
              (click)="enterDev('user', 'USER')"
              class="login__dev-btn--user"
            >
              Entrar como user (acesso restrito)
            </button>
          </div>
        </div>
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
      .login__help {
        margin: var(--space-6) 0 var(--space-2) 0;
        font-size: var(--font-size-sm);
        color: var(--color-gray-600);
        text-align: center;
      }
      .login__note {
        margin: 0;
        font-size: var(--font-size-xs);
        color: var(--color-gray-400);
        text-align: center;
        border-top: 1px solid var(--color-gray-100);
        padding-top: var(--space-4);
      }

      /* --- Modo de desenvolvimento --- */
      .login__dev {
        margin-top: var(--space-8);
        padding: var(--space-6);
        background: var(--color-gray-50);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
      }
      .login__dev-title {
        display: flex;
        align-items: center;
        gap: var(--space-2);
        font-size: var(--font-size-sm);
        font-weight: var(--font-weight-bold);
        text-transform: uppercase;
        letter-spacing: 0.05em;
        color: var(--color-primary);
        margin: 0 0 var(--space-3) 0;
      }
      .login__dev-message {
        margin: 0 0 var(--space-4) 0;
        font-size: var(--font-size-sm);
        color: var(--color-gray-600);
        text-align: center;
        line-height: var(--line-height-relaxed);
      }
      .login__dev-buttons {
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
      }
      .login__dev-btn--admin {
        justify-content: center;
      }
      .login__dev-btn--user {
        justify-content: center;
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
      this.router.navigate(['/dashboard']);
    } catch (err: unknown) {
      const apiError = err as { status?: number; message?: string };
      this.error.set(this.mensagemParaUsuario(apiError));
      this.toast.error('Erro de autenticação', this.error());
    }
  }

  /**
   * Converte o erro da API em uma mensagem amigável para o usuário,
   * com base no status HTTP retornado pelo backend.
   */
  private mensagemParaUsuario(apiError: { status?: number; message?: string }): string {
    const status = apiError?.status;

    // Se o backend enviou uma mensagem específica, usamos ela.
    if (apiError?.message) {
      return apiError.message;
    }

    switch (status) {
      case 404:
        return 'Usuário não encontrado. Verifique o nome de usuário e tente novamente.';
      case 401:
        return 'Senha inválida. Verifique sua senha e tente novamente.';
      case 403:
        return 'Usuário desativado. Entre em contato com o administrador do sistema.';
      case 500:
        return 'Erro interno do servidor. Tente novamente mais tarde.';
      case 0:
        return 'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.';
      default:
        return 'Falha ao autenticar. Verifique usuário e senha.';
    }
  }

  /** Entra no modo desenvolvimento sem chamar o backend. */
  enterDev(username: string, role: string): void {
    this.error.set('');
    this.authService.loginDev(username, role);
  }
}
