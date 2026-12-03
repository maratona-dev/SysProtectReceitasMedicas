import { Component, signal, inject, effect } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  FormsModule,
  ReactiveFormsModule,
  FormBuilder,
  Validators,
} from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { ButtonComponent } from '../../shared/components/button/button.component';
import { InputComponent } from '../../shared/components/input/input.component';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule, ButtonComponent, InputComponent],
  templateUrl: './login.page.html',
  styleUrl: './login.page.css',
})
export class LoginPage {
  private readonly fb = new FormBuilder();
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly form = this.fb.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  readonly loading = signal(false);
  readonly error = signal('');

  constructor() {
    effect(() => {
      if (this.auth.getToken()) {
        void this.router.navigateByUrl('/dashboard');
      }
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.error.set('');

    const { username, password } = this.form.value;

    this.auth
      .login({ username: username ?? '', password: password ?? '' })
      .subscribe({
        next: () => {
          void this.router.navigateByUrl('/dashboard');
        },
        error: (err) => {
          const status = err?.status;
          this.error.set(
            status === 401
              ? 'Usuário ou senha inválidos. Tente novamente.'
              : 'Erro ao tentar autenticar. Tente novamente.'
          );
          this.loading.set(false);
        },
      });
  }
}
