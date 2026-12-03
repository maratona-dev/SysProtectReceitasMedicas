import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormBuilder,
  FormGroup,
  FormControl,
  Validators,
  AbstractControl,
  ValidationErrors,
} from '@angular/forms';
import { ReceitaService } from './services/receita.service';
import { ReceitaRequest, ReceitaItemRequest } from './models/receita.models';
import { PageHeaderComponent } from '../../shared/components/page-header/page-header.component';
import { ButtonComponent } from '../../shared/components/button/button.component';
import { InputComponent } from '../../shared/components/input/input.component';
import { AlertComponent } from '../../shared/components/alert/alert.component';
import { ToastService } from '../../shared/services/toast.service';

@Component({
  selector: 'app-receita-create',
  imports: [CommonModule, ReactiveFormsModule, PageHeaderComponent, ButtonComponent, InputComponent, AlertComponent],
  template: `
    <div class="receita-create">
      <app-page-header
        title="Nova Receita"
        subtitle="Preencha os dados da receita médica"
      >
        <div slot="actions">
          <button app-button variant="outline" routerLink="/receitas">Voltar</button>
        </div>
      </app-page-header>

      <app-alert *ngIf="formError()" variant="error" [closable]="false">
        {{ formError() }}
      </app-alert>

      <form [formGroup]="form()" class="create__form" (ngSubmit)="onSubmit()">
        <div class="create__section">
          <h3 class="create__section-title">Identificação da receita</h3>
          <div class="create__grid">
            <app-input
              label="Código da receita *"
              placeholder="Ex: RECE-2024-0001"
              formControlName="codigoReceita"
            ></app-input>

            <app-input
              label="Hash do conteúdo *"
              placeholder="Hash SHA-256 do conteúdo"
              formControlName="hashConteudo"
            ></app-input>

            <app-input
              label="Data de emissão *"
              type="datetime-local"
              formControlName="dataEmissao"
            ></app-input>


            <app-input
              label="Data de validade *"
              type="date"
              formControlName="dataValidade"
            ></app-input>

            <app-input
              label="Assinatura digital"
              placeholder="Assinatura (opcional)"
              formControlName="assinaturaDigital"
            ></app-input>
          </div>
        </div>

        <div class="create__section">
          <h3 class="create__section-title">Pessoa envolvida</h3>
          <div class="create__grid">
            <app-input
              label="ID do paciente *"
              placeholder="UUID do paciente"
              formControlName="pacienteId"
              hint="Endpoint de pacientes não implementado no backend"
            ></app-input>

            <app-input
              label="ID do médico *"
              placeholder="UUID do médico"
              formControlName="medicoId"
              hint="Endpoint de médicos não implementado no backend"
            ></app-input>

            <app-input
              label="ID da unidade gestora *"
              placeholder="UUID da unidade gestora"
              formControlName="unidadeGestoraId"
              hint="Endpoint de unidades gestoras não implementado no backend"
            ></app-input>
          </div>
        </div>

        <div class="create__section">
          <h3 class="create__section-title">Medicamentos (itens)</h3>
          <p class="create__hint">Adicione ao menos um medicamento.</p>
          <div class="items-list">
            @for (item of items(); track $index) {
              <div class="item-row">
                <app-input
                  label="ID do medicamento *"
                  placeholder="UUID"
                  [formControl]="item.medicamentoId"
                ></app-input>
                <app-input
                  label="Dosagem prescrita *"
                  placeholder="Ex: 500"
                  [formControl]="item.dosagemPrescrita"
                ></app-input>
                <app-input
                  label="Quantidade *"
                  type="number"
                  placeholder="1"
                  [formControl]="item.quantidade"
                ></app-input>
                <app-input
                  label="Posologia"
                  placeholder="Ex: 1x ao dia"
                  [formControl]="item.posologia"
                ></app-input>
                <button
                  app-button
                  variant="danger"
                  size="sm"
                  (click)="removeItem($index)"
                >
                  Remover
                </button>
              </div>
            }
          </div>
          <button
            app-button
            variant="secondary"
            type="button"
            (click)="addItem()"
          >
            + Adicionar medicamento
          </button>
        </div>

        <div class="create__actions">
          <button app-button variant="outline" type="button" routerLink="/receitas">Cancelar</button>
          <button
            app-button
            variant="primary"
            type="submit"
            [disabled]="submitting() || form().invalid"
          >
            {{ submitting() ? 'Cadastrando...' : 'Cadastrar receita' }}
          </button>
        </div>

        <p class="create__note">
          <strong>Nota:</strong> os selects de paciente, médico, medicamento e unidade gestora
          dependem de endpoints que ainda não estão implementados no backend. Os IDs devem ser
          informados manualmente (UUID).
        </p>
      </form>
    </div>
  `,
  styles: [
    `
      :host {
        display: block;
      }
      .receita-create {
        display: flex;
        flex-direction: column;
        gap: var(--space-4);
      }
      .create__form {
        display: flex;
        flex-direction: column;
        gap: var(--space-5);
      }
      .create__section {
        background: var(--color-white);
        border: 1px solid var(--color-gray-200);
        border-radius: var(--border-radius-lg);
        padding: var(--space-6);
        box-shadow: var(--shadow-sm);
      }
      .create__section-title {
        font-size: var(--font-size-lg);
        margin: 0 0 var(--space-4) 0;
        color: var(--color-primary);
      }
      .create__grid {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
        gap: var(--space-4);
      }
      .items-list {
        display: flex;
        flex-direction: column;
        gap: var(--space-3);
      }
      .item-row {
        display: grid;
        grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
        gap: var(--space-3);
        align-items: end;
      }
      .create__actions {
        display: flex;
        justify-content: flex-end;
        gap: var(--space-3);
        margin-top: var(--space-2);
      }
      .create__hint {
        margin: 0 0 var(--space-3) 0;
        font-size: var(--font-size-sm);
        color: var(--color-gray-500);
      }
      .create__note {
        margin: 0;
        font-size: var(--font-size-xs);
        color: var(--color-gray-400);
        border-top: 1px solid var(--color-gray-100);
        padding-top: var(--space-4);
      }
    `,
  ],
})
export class ReceitaCreatePageComponent {
  private readonly fb = inject(FormBuilder);
  private readonly receitaService = inject(ReceitaService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly form = signal<FormGroup>(this.createForm());
  readonly submitting = signal(false);
  readonly formError = signal<string>('');

  private createForm(): FormGroup {
    return this.fb.group({
      codigoReceita: ['', [Validators.required, Validators.maxLength(64)]],
      hashConteudo: ['', [Validators.required, Validators.maxLength(128)]],
      dataEmissao: ['', [Validators.required]],
      dataValidade: ['', [Validators.required]],
      assinaturaDigital: [''],
      pacienteId: ['', [Validators.required]],
      medicoId: ['', [Validators.required]],
      unidadeGestoraId: ['', [Validators.required]],
      itens: this.fb.array([], [this.atLeastOneItem]),
    });
  }

  private get itemsArray() {
    return this.form().get('itens') as import('@angular/forms').FormArray;
  }

  items(): {
    medicamentoId: FormControl;
    dosagemPrescrita: FormControl;
    quantidade: FormControl;
    posologia: FormControl;
  }[] {
    return (this.itemsArray.controls ?? []).map((c) => {
      const g = c as FormGroup;
      return {
        medicamentoId: g.get('medicamentoId') as FormControl,
        dosagemPrescrita: g.get('dosagemPrescrita') as FormControl,
        quantidade: g.get('quantidade') as FormControl,
        posologia: g.get('posologia') as FormControl,
      };
    });
  }

  addItem(): void {
    this.itemsArray.push(
      this.fb.group({
        medicamentoId: ['', [Validators.required]],
        dosagemPrescrita: ['', [Validators.required]],
        quantidade: ['', [Validators.required, Validators.min(1)]],
        posologia: [''],
      })
    );
  }

  removeItem(index: number): void {
    if (this.itemsArray.length > 1) {
      this.itemsArray.removeAt(index);
    }
  }

  private atLeastOneItem(control: AbstractControl): ValidationErrors | null {
    const arr = control as import('@angular/forms').FormArray;
    return arr.length > 0 ? null : { atLeastOne: true };
  }

  async onSubmit(): Promise<void> {
    this.formError.set('');
    if (this.form().invalid) {
      this.form().markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    const raw = this.form().getRawValue() as ReceitaRequest & { itens: ReceitaItemRequest[] };

    // O input datetime-local retorna "YYYY-MM-DDTHH:MM" (sem segundos).
    // O backend (LocalDateTime via Jackson) espera ISO-8601 com segundos.
    const dataEmissao = raw.dataEmissao
      ? raw.dataEmissao.includes('T') && !raw.dataEmissao.endsWith(':00')
        ? raw.dataEmissao + ':00'
        : raw.dataEmissao
      : '';

    const request: ReceitaRequest = {
      codigoReceita: raw.codigoReceita,
      hashConteudo: raw.hashConteudo,
      dataEmissao,
      dataValidade: raw.dataValidade,
      assinaturaDigital: raw.assinaturaDigital || undefined,
      pacienteId: raw.pacienteId,
      medicoId: raw.medicoId,
      unidadeGestoraId: raw.unidadeGestoraId,
      itens: (raw.itens ?? []).map((i) => ({
        medicamentoId: i.medicamentoId,
        dosagemPrescrita: i.dosagemPrescrita,
        quantidade: i.quantidade,
        posologia: i.posologia || undefined,
      })),
    };

    try {
      await firstValueFrom(this.receitaService.criar(request));
      this.toast.success('Receita cadastrada', 'A receita foi criada e enviada para análise.');
      this.router.navigate(['/receitas']);
    } catch (err: unknown) {
      const apiError = err as { message?: string };
      this.formError.set(apiError?.message || 'Erro ao cadastrar receita.');
      this.toast.error('Erro', this.formError());
    } finally {
      this.submitting.set(false);
    }
  }
}
