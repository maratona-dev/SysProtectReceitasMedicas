import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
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
import { LookupOption, ReferenceDataService } from './services/reference-data.service';

@Component({
  selector: 'app-receita-create',
  imports: [CommonModule, RouterLink, ReactiveFormsModule, PageHeaderComponent, ButtonComponent, InputComponent, AlertComponent],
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
      <app-alert *ngIf="referencesError()" variant="error" [closable]="false">
        {{ referencesError() }}
      </app-alert>
      <div *ngIf="referencesLoading()" class="alert alert-info" role="status">
        Carregando pacientes, médicos, unidades e medicamentos…
      </div>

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
            <div>
              <label class="form-label" for="pacienteId">Paciente *</label>
              <select id="pacienteId" class="form-select" formControlName="pacienteId">
                <option value="">Selecione um paciente</option>
                <option *ngFor="let patient of patients()" [value]="patient.id">{{ patient.label }}</option>
              </select>
            </div>
            <div>
              <label class="form-label" for="medicoId">Médico *</label>
              <select id="medicoId" class="form-select" formControlName="medicoId">
                <option value="">Selecione um médico</option>
                <option *ngFor="let doctor of doctors()" [value]="doctor.id">
                  {{ doctor.label }}{{ doctor.detail ? ' — ' + doctor.detail : '' }}
                </option>
              </select>
            </div>
            <div>
              <label class="form-label" for="unidadeGestoraId">Unidade gestora *</label>
              <select id="unidadeGestoraId" class="form-select" formControlName="unidadeGestoraId">
                <option value="">Selecione uma unidade</option>
                <option *ngFor="let unit of units()" [value]="unit.id">
                  {{ unit.label }}{{ unit.detail ? ' — ' + unit.detail : '' }}
                </option>
              </select>
            </div>
          </div>
        </div>

        <div class="create__section">
          <h3 class="create__section-title">Medicamentos (itens)</h3>
          <p class="create__hint">Adicione ao menos um medicamento.</p>
          <div class="items-list">
            @for (item of items(); track $index) {
              <div class="item-row">
                <div>
                  <label class="form-label" [for]="'medicamento-' + $index">Medicamento *</label>
                  <select class="form-select" [id]="'medicamento-' + $index" [formControl]="item.medicamentoId">
                    <option value="">Selecione um medicamento</option>
                    <option *ngFor="let medicine of medicines()" [value]="medicine.id">
                      {{ medicine.label }}{{ medicine.detail ? ' — ' + medicine.detail : '' }}
                    </option>
                  </select>
                </div>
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
export class ReceitaCreatePageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly receitaService = inject(ReceitaService);
  private readonly referenceService = inject(ReferenceDataService);
  private readonly router = inject(Router);
  private readonly toast = inject(ToastService);

  readonly form = signal<FormGroup>(this.createForm());
  readonly submitting = signal(false);
  readonly formError = signal<string>('');
  readonly referencesError = signal<string>('');
  readonly referencesLoading = signal(true);
  readonly patients = signal<LookupOption[]>([]);
  readonly doctors = signal<LookupOption[]>([]);
  readonly units = signal<LookupOption[]>([]);
  readonly medicines = signal<LookupOption[]>([]);

  async ngOnInit(): Promise<void> {
    const results = await Promise.allSettled([
      firstValueFrom(this.referenceService.pacientes()),
      firstValueFrom(this.referenceService.medicos()),
      firstValueFrom(this.referenceService.unidadesAtivas()),
      firstValueFrom(this.referenceService.medicamentos()),
    ]);
    const [patients, doctors, units, medicines] = results;
    if (patients.status === 'fulfilled') this.patients.set(patients.value.content);
    if (doctors.status === 'fulfilled') this.doctors.set(doctors.value.content);
    if (units.status === 'fulfilled') this.units.set(units.value);
    if (medicines.status === 'fulfilled') this.medicines.set(medicines.value.content);
    if (results.some((result) => result.status === 'rejected')) {
      this.referencesError.set('Não foi possível carregar todos os cadastros. Atualize a página ou contate o administrador.');
    }
    this.referencesLoading.set(false);
  }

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
    if (this.referencesError()) return;
    if (this.form().invalid) {
      this.form().markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    const raw = this.form().getRawValue() as ReceitaRequest & { itens: ReceitaItemRequest[] };

    const request: ReceitaRequest = {
      codigoReceita: raw.codigoReceita,
      hashConteudo: raw.hashConteudo,
      dataEmissao: raw.dataEmissao.length === 16 ? `${raw.dataEmissao}:00` : raw.dataEmissao,
      dataValidade: raw.dataValidade,
      assinaturaDigital: raw.assinaturaDigital || undefined,
      pacienteId: raw.pacienteId,
      medicoId: raw.medicoId,
      unidadeGestoraId: raw.unidadeGestoraId,
      itens: (raw.itens ?? []).map((i) => ({
        medicamentoId: i.medicamentoId,
        dosagemPrescrita: i.dosagemPrescrita,
        quantidade: Number(i.quantidade),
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
