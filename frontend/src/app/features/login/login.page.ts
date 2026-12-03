import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../core/auth/auth.service';
import { ToastService } from '../../shared/services/toast.service';
import { InputComponent } from '../../shared/components/input/input.component';
import { AlertComponent } from '../../shared/components/alert/alert.component';
import { QRCodeComponent } from 'angularx-qrcode';

@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule, InputComponent, AlertComponent, QRCodeComponent],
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

        <form *ngIf="step() === 'credentials'" class="login__form" (ngSubmit)="onSubmit()">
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

        <section *ngIf="step() === 'mfa-setup' || step() === 'mfa-verify'" class="mfa">
          <h2 class="h5">{{ step() === 'mfa-setup' ? 'Configure a autenticação em duas etapas' : 'Confirme sua identidade' }}</h2>
          <p *ngIf="step() === 'mfa-setup'">
            Escaneie o QR Code com um aplicativo autenticador e informe o código de seis dígitos.
          </p>
          <p *ngIf="step() === 'mfa-verify'">
            Informe o código atual do seu aplicativo autenticador.
          </p>
          <div *ngIf="step() === 'mfa-setup'" class="mfa__setup">
            <qrcode
              *ngIf="otpauthUri()"
              [qrdata]="otpauthUri()"
              [width]="200"
              [errorCorrectionLevel]="'M'"
              aria-label="QR Code para configurar o autenticador"
            ></qrcode>
            <p class="mfa__secret">
              <strong>Chave de configuração:</strong> {{ totpSecret() }}
            </p>
            <p class="small text-secondary">
              Guarde a chave em local seguro. Ela será exibida somente durante esta configuração.
            </p>
          </div>
          <form class="login__form" (ngSubmit)="completeMfa()">
            <label class="form-label" for="mfa-code">Código de verificação</label>
            <input
              id="mfa-code"
              class="form-control"
              type="text"
              inputmode="numeric"
              autocomplete="one-time-code"
              maxlength="6"
              pattern="[0-9]{6}"
              [(ngModel)]="mfaCode"
              name="mfaCode"
              (input)="onMfaCodeInput($event)"
              required
            >
            <button
              class="login__submit btn btn-primary"
              type="submit"
              [disabled]="authenticating() || mfaCode.length !== 6"
            >
              {{ authenticating() ? 'Verificando...' : 'Verificar e continuar' }}
            </button>
            <button class="btn btn-link" type="button" (click)="returnToCredentials()">
              Voltar ao login
            </button>
          </form>
        </section>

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
      .mfa {
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
      }
      .mfa__setup {
        display: flex;
        align-items: center;
        flex-direction: column;
        gap: var(--space-2);
      }
      .mfa__secret {
        margin: 0;
        overflow-wrap: anywhere;
        text-align: center;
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
  mfaCode = '';
  error = signal<string>('');
  readonly step = signal<'credentials' | 'mfa-setup' | 'mfa-verify'>('credentials');
  readonly otpauthUri = signal('');
  readonly totpSecret = signal('');
  private challengeToken = '';

  protected authenticating(): boolean {
    return this.authService.status() === 'authenticating';
  }

  protected formValid(): boolean {
    return Boolean(this.username && this.password);
  }

  async onSubmit(): Promise<void> {
    this.error.set('');
    try {
      const response = await this.authService.login({
        username: this.username,
        password: this.password,
      });
      this.password = '';
      this.challengeToken = response.challengeToken ?? '';
      if (response.stage === 'MFA_SETUP_REQUIRED') {
        this.totpSecret.set(response.totpSecret ?? '');
        this.otpauthUri.set(response.otpauthUri ?? '');
        this.step.set('mfa-setup');
        return;
      }
      if (response.stage === 'MFA_REQUIRED') {
        this.totpSecret.set('');
        this.otpauthUri.set('');
        this.step.set('mfa-verify');
        return;
      }
      this.finishLogin();
    } catch (err: unknown) {
      const apiError = err as { message?: string };
      this.error.set(apiError?.message || 'Falha ao autenticar. Verifique usuário e senha.');
      this.toast.error('Erro de autenticação', this.error());
    }
  }

  async completeMfa(): Promise<void> {
    this.error.set('');
    try {
      await this.authService.completeMfa({
        challengeToken: this.challengeToken,
        code: this.mfaCode,
      });
      this.finishLogin();
    } catch (err: unknown) {
      const apiError = err as { message?: string };
      this.error.set(apiError?.message || 'Código inválido ou expirado. Tente novamente.');
      this.toast.error('Falha na verificação', this.error());
    }
  }

  onMfaCodeInput(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.mfaCode = input.value.replace(/\D/g, '').slice(0, 6);
  }

  returnToCredentials(): void {
    this.challengeToken = '';
    this.mfaCode = '';
    this.totpSecret.set('');
    this.otpauthUri.set('');
    this.step.set('credentials');
  }

  private finishLogin(): void {
    this.toast.success('Bem-vindo', 'Autenticação em duas etapas concluída.');
    this.router.navigate([this.authService.hasRole('ADMIN') ? '/dashboard' : '/ocr']);
  }

}
