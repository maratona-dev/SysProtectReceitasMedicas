import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, effect, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ReceitaService } from './services/receita.service';
import { OcrService } from './services/ocr.service';
import { LookupOption, ReferenceDataService } from './services/reference-data.service';
import { EnumCatalogService } from '../admin/enum-catalog.service';
import { UnitContextService } from '../../core/services/unit-context.service';
import {
  ReceitaProcessamentoResponse,
  ReceitaRequest,
} from './models/receita.models';
import { ToastService } from '../../shared/services/toast.service';

const MAX_FILE_SIZE = 10 * 1024 * 1024;
const ALLOWED_TYPES = new Set(['image/png', 'image/jpeg', 'image/tiff', 'image/bmp']);

@Component({
  selector: 'app-ocr-submission',
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <main class="ocr-page">
      <header class="page-heading">
        <div>
          <span class="eyebrow">SysProtect · envio protegido</span>
          <h1>Enviar receita médica</h1>
          <p>Envie uma foto, revise os dados lidos e confirme o cadastro para análise.</p>
        </div>
        <p *ngIf="referencesLoading()" class="form-hint">Carregando cadastros disponíveis…</p>
        <p *ngIf="!unitContext.loading() && !unitContext.units().length" class="form-hint">
          Sua conta não possui uma unidade gestora ativa. Solicite a associação ao administrador.
        </p>
      </header>

      <div *ngIf="error()" class="alert alert-danger" role="alert">{{ error() }}</div>

      <section *ngIf="created()" class="success-panel" aria-live="polite">
        <div class="success-icon" aria-hidden="true">✓</div>
        <div>
          <h2>Receita cadastrada</h2>
          <p>O cadastro foi encaminhado pelo backend para análise assíncrona.</p>
          <dl>
            <div><dt>Código</dt><dd>{{ created()?.codigoReceita }}</dd></div>
            <div><dt>Protocolo</dt><dd class="mono">{{ created()?.receitaId }}</dd></div>
            <div><dt>Processamento</dt><dd>{{ processingStatusLabels()[created()?.status ?? ''] ?? created()?.status }}</dd></div>
          </dl>
          <button type="button" class="btn btn-primary" (click)="startAnother()">
            Enviar outra receita
          </button>
        </div>
      </section>

      <ng-container *ngIf="!created()">
        <section class="upload-card">
          <div class="step-heading">
            <span class="step-number">01</span>
            <div><h2>Foto da receita</h2><p>PNG, JPG, TIFF ou BMP · máximo 10 MB</p></div>
          </div>

          <label class="drop-zone" [class.drop-zone--selected]="selectedFile()">
            <input
              #fileInput
              type="file"
              accept="image/png,image/jpeg,image/tiff,image/bmp"
              (change)="onFileSelected($event)"
              aria-label="Selecionar imagem da receita"
            >
            <img *ngIf="previewUrl()" [src]="previewUrl()" alt="Prévia da receita selecionada">
            <ng-container *ngIf="!previewUrl()">
              <span class="upload-icon" aria-hidden="true">↑</span>
              <strong>Escolha uma foto da receita</strong>
              <small>Prefira uma imagem nítida, sem cortes e com boa iluminação.</small>
            </ng-container>
            <span *ngIf="selectedFile()" class="file-name">{{ selectedFile()?.name }}</span>
          </label>

          <button
            type="button"
            class="btn btn-primary"
            [disabled]="!selectedFile() || extracting()"
            (click)="extractText()"
          >
            {{ extracting() ? 'Lendo imagem…' : extracted() ? 'Ler novamente' : 'Ler com OCR' }}
          </button>
        </section>

        <section *ngIf="extracted()" class="review-card">
          <div class="step-heading">
            <span class="step-number">02</span>
            <div><h2>Revise antes de salvar</h2><p>Os campos são editáveis; confirme os dados da receita.</p></div>
          </div>

          <form [formGroup]="form" (ngSubmit)="save()">
            <div class="form-section">
              <h3>Dados identificados</h3>
              <div class="form-grid">
                <label class="field">
                  <span>Código da receita</span>
                  <input class="form-control" formControlName="codigoReceita" autocomplete="off">
                </label>
                <label class="field">
                  <span>Data de emissão</span>
                  <input class="form-control" type="datetime-local" formControlName="dataEmissao">
                </label>
                <label class="field">
                  <span>Data de validade</span>
                  <input class="form-control" type="date" formControlName="dataValidade">
                </label>
                <label class="field field--wide">
                  <span>Assinatura digital <small>(opcional)</small></span>
                  <input class="form-control" formControlName="assinaturaDigital">
                </label>
              </div>
              <p class="form-hint">
                Se o OCR não identificar um dado, preencha-o manualmente. Não confirme informações
                que não estejam corretas na receita.
              </p>
            </div>

            <div class="form-section">
              <h3>Vínculos no cadastro</h3>
              <p class="form-hint">
                Selecione os cadastros já existentes. As opções exibidas respeitam os vínculos e
                as unidades gestoras associados à sua conta.
              </p>
              <div class="form-grid">
                <label class="field">
                  <span>Paciente</span>
                  <select class="form-select" formControlName="pacienteId" [disabled]="referencesLoading()">
                    <option value="">Selecione um paciente</option>
                    <option *ngFor="let option of patients()" [value]="option.id">{{ option.label }}</option>
                  </select>
                </label>
                <label class="field">
                  <span>Médico</span>
                  <select class="form-select" formControlName="medicoId" [disabled]="referencesLoading()">
                    <option value="">Selecione um médico</option>
                    <option *ngFor="let option of doctors()" [value]="option.id">
                      {{ option.label }}<ng-container *ngIf="option.detail"> · {{ option.detail }}</ng-container>
                    </option>
                  </select>
                </label>
                <label class="field">
                  <span>Unidade gestora</span>
                  <select
                    class="form-select"
                    formControlName="unidadeGestoraId"
                    [disabled]="referencesLoading() || unitContext.loading() || !unitContext.units().length"
                    (change)="onUnitSelectionChanged($event)"
                  >
                    <option value="">Selecione uma unidade</option>
                    <option *ngFor="let option of unitContext.units()" [value]="option.id">{{ option.label }}</option>
                  </select>
                </label>
                <label class="field">
                  <span>Medicamento</span>
                  <select class="form-select" formControlName="medicamentoId" [disabled]="referencesLoading()">
                    <option value="">Selecione um medicamento</option>
                    <option *ngFor="let option of medicines()" [value]="option.id">
                      {{ option.label }}<ng-container *ngIf="option.detail"> · {{ option.detail }}</ng-container>
                    </option>
                  </select>
                </label>
                <label class="field">
                  <span>Dosagem prescrita</span>
                  <input class="form-control" formControlName="dosagemPrescrita" placeholder="Ex.: 500">
                </label>
                <label class="field">
                  <span>Quantidade</span>
                  <input class="form-control" type="number" min="1" formControlName="quantidade">
                </label>
                <label class="field field--wide">
                  <span>Posologia</span>
                  <input class="form-control" formControlName="posologia" placeholder="Ex.: 1 comprimido a cada 8 horas">
                </label>
              </div>
            </div>

            <details class="ocr-text">
              <summary>Texto reconhecido pelo OCR</summary>
              <pre>{{ ocrText() }}</pre>
            </details>

            <div class="form-actions">
              <button type="button" class="btn btn-outline-secondary" (click)="startAnother()">Cancelar</button>
              <button type="submit" class="btn btn-primary" [disabled]="saving() || form.invalid">
                {{ saving() ? 'Salvando…' : 'Salvar e enviar para análise' }}
              </button>
            </div>
          </form>
        </section>
      </ng-container>
    </main>
  `,
  styles: [`
    :host { display: block; }
    .ocr-page { display: grid; gap: 1.25rem; max-width: 70rem; margin: 0 auto; }
    .page-heading h1 { margin: .25rem 0 .4rem; color: var(--color-primary); }
    .page-heading p { margin: 0; color: var(--color-gray-600); }
    .eyebrow { color: var(--color-secondary); font-size: .75rem; font-weight: 700; letter-spacing: .12em; text-transform: uppercase; }
    .upload-card, .review-card, .success-panel {
      padding: clamp(1rem, 3vw, 2rem);
      border: 1px solid var(--color-gray-200);
      border-radius: 1rem;
      background: #fff;
      box-shadow: var(--shadow-sm);
    }
    .step-heading { display: flex; align-items: flex-start; gap: .85rem; margin-bottom: 1.25rem; }
    .step-number {
      display: grid; place-items: center; flex: 0 0 2.25rem; height: 2.25rem;
      border-radius: 50%; color: #fff; background: var(--color-primary); font-weight: 700;
    }
    .step-heading h2 { margin: .15rem 0 .25rem; font-size: 1.15rem; }
    .step-heading p { margin: 0; color: var(--color-gray-500); font-size: .9rem; }
    .drop-zone {
      display: flex; min-height: 12rem; margin-bottom: 1rem; padding: 1rem;
      flex-direction: column; align-items: center; justify-content: center; gap: .5rem;
      border: 2px dashed var(--color-gray-300); border-radius: .75rem; background: var(--color-gray-50);
      text-align: center; cursor: pointer; overflow: hidden;
    }
    .drop-zone--selected { border-color: var(--color-secondary); }
    .drop-zone input { position: absolute; width: 1px; height: 1px; opacity: 0; }
    .drop-zone img { max-height: 20rem; width: auto; object-fit: contain; border-radius: .5rem; }
    .upload-icon { font-size: 2rem; color: var(--color-secondary); }
    .drop-zone small, .file-name { color: var(--color-gray-500); }
    .form-section { padding: 1.25rem 0; border-bottom: 1px solid var(--color-gray-100); }
    .form-section h3 { margin-bottom: .85rem; font-size: 1rem; }
    .form-hint { color: var(--color-warning); font-size: .9rem; }
    .form-grid { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 1rem; }
    .field { display: grid; gap: .4rem; }
    .field span { font-size: .875rem; font-weight: 600; }
    .field span small { color: var(--color-gray-500); font-weight: 400; }
    .field--wide { grid-column: 1 / -1; }
    .mono { font-family: var(--font-mono); }
    .ocr-text { margin-top: 1rem; color: var(--color-gray-700); }
    .ocr-text summary { cursor: pointer; font-weight: 600; }
    .ocr-text pre { max-height: 16rem; margin-top: .75rem; padding: 1rem; overflow: auto; white-space: pre-wrap; background: var(--color-gray-50); border-radius: .5rem; }
    .form-actions { display: flex; justify-content: flex-end; gap: .75rem; margin-top: 1.5rem; }
    .success-panel { display: flex; gap: 1rem; align-items: flex-start; }
    .success-icon { display: grid; place-items: center; width: 2.5rem; height: 2.5rem; flex: 0 0 2.5rem; color: #fff; background: var(--color-success); border-radius: 50%; font-weight: 700; }
    .success-panel h2 { margin-bottom: .5rem; }
    .success-panel dl { display: flex; flex-wrap: wrap; gap: 1rem 2rem; margin: 1rem 0; }
    .success-panel dt { color: var(--color-gray-500); font-size: .75rem; text-transform: uppercase; }
    .success-panel dd { margin: 0; }
    @media (max-width: 600px) {
      .form-grid { grid-template-columns: 1fr; }
      .field--wide { grid-column: auto; }
      .form-actions { flex-direction: column-reverse; }
      .form-actions .btn { width: 100%; }
    }
  `],
})
export class OcrSubmissionPageComponent implements OnInit, OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly ocrService = inject(OcrService);
  private readonly receitaService = inject(ReceitaService);
  private readonly referenceService = inject(ReferenceDataService);
  private readonly enumCatalogService = inject(EnumCatalogService);
  readonly unitContext = inject(UnitContextService);
  private readonly toast = inject(ToastService);

  readonly patients = signal<LookupOption[]>([]);
  readonly doctors = signal<LookupOption[]>([]);
  readonly medicines = signal<LookupOption[]>([]);
  readonly referencesLoading = signal(true);
  readonly processingStatusLabels = signal<Record<string, string>>({});
  readonly selectedFile = signal<File | null>(null);
  readonly previewUrl = signal<string | null>(null);
  readonly ocrText = signal('');
  readonly extracted = signal(false);
  readonly extracting = signal(false);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly created = signal<ReceitaProcessamentoResponse | null>(null);

  readonly form = this.fb.group({
    codigoReceita: ['', [Validators.required, Validators.maxLength(64)]],
    hashConteudo: ['', [Validators.required, Validators.maxLength(128)]],
    dataEmissao: ['', Validators.required],
    dataValidade: ['', Validators.required],
    assinaturaDigital: [''],
    pacienteId: ['', Validators.required],
    medicoId: ['', Validators.required],
    unidadeGestoraId: ['', Validators.required],
    medicamentoId: ['', Validators.required],
    dosagemPrescrita: ['', Validators.required],
    quantidade: [1, [Validators.required, Validators.min(1)]],
    posologia: [''],
  });

  constructor() {
    effect(() => {
      const unitId = this.unitContext.selectedUnitId();
      if (unitId && this.form.controls.unidadeGestoraId.value !== unitId) {
        this.form.controls.unidadeGestoraId.setValue(unitId);
      }
    });
  }

  async ngOnInit(): Promise<void> {
    const requests = await Promise.allSettled([
      firstValueFrom(this.referenceService.pacientes()),
      firstValueFrom(this.referenceService.medicos()),
      firstValueFrom(this.referenceService.medicamentos()),
      firstValueFrom(this.enumCatalogService.listar()),
    ]);
    const [patients, doctors, medicines, enums] = requests;
    if (patients.status === 'fulfilled') this.patients.set(patients.value.content);
    if (doctors.status === 'fulfilled') this.doctors.set(doctors.value.content);
    if (medicines.status === 'fulfilled') this.medicines.set(medicines.value.content);
    if (enums.status === 'fulfilled') {
      this.processingStatusLabels.set(Object.fromEntries(
        enums.value.statusProcessamentoReceita.map((item) => [item.codigo, item.descricao]),
      ));
    }
    if (requests.some((request) => request.status === 'rejected')) {
      this.error.set('Não foi possível carregar todos os cadastros. Atualize a página ou contate o administrador.');
    }
    this.referencesLoading.set(false);
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.error.set('');
    this.extracted.set(false);
    this.ocrText.set('');
    this.form.reset({
      quantidade: 1,
      unidadeGestoraId: this.unitContext.selectedUnitId(),
    });
    this.revokePreview();

    if (!file) {
      this.selectedFile.set(null);
      return;
    }

    if (!ALLOWED_TYPES.has(file.type)) {
      this.selectedFile.set(null);
      this.error.set('Formato inválido. Envie PNG, JPG, TIFF ou BMP.');
      input.value = '';
      return;
    }
    if (file.size > MAX_FILE_SIZE) {
      this.selectedFile.set(null);
      this.error.set('A imagem ultrapassa o limite de 10 MB.');
      input.value = '';
      return;
    }
    if (file.size === 0) {
      this.selectedFile.set(null);
      this.error.set('O arquivo selecionado está vazio.');
      input.value = '';
      return;
    }

    this.selectedFile.set(file);
    this.previewUrl.set(URL.createObjectURL(file));
    input.value = '';
  }

  onUnitSelectionChanged(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.unitContext.select(select.value);
  }

  async extractText(): Promise<void> {
    const file = this.selectedFile();
    if (!file) return;

    this.error.set('');
    this.extracting.set(true);
    try {
      const [result, hash] = await Promise.all([
        firstValueFrom(this.ocrService.extract(file)),
        this.sha256(file),
      ]);
      this.ocrText.set(result.text);
      const dates = extractDates(result.text);
      this.form.patchValue({
        codigoReceita: extractCode(result.text) ?? '',
        hashConteudo: hash,
        dataEmissao: dates.emissao ?? '',
        dataValidade: dates.validade ?? '',
      });
      this.extracted.set(true);
    } catch (error: unknown) {
      this.error.set(errorMessage(error, 'Não foi possível ler a imagem. Tente novamente.'));
    } finally {
      this.extracting.set(false);
    }
  }

  async save(): Promise<void> {
    this.error.set('');
    const image = this.selectedFile();
    if (!image || !this.extracted() || this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Confira os campos obrigatórios antes de salvar.');
      return;
    }

    this.saving.set(true);
    const value = this.form.getRawValue();
    const request: ReceitaRequest = {
      codigoReceita: value.codigoReceita!,
      hashConteudo: value.hashConteudo!,
      dataEmissao: value.dataEmissao!.length === 16
        ? `${value.dataEmissao}:00`
        : value.dataEmissao!,
      dataValidade: value.dataValidade!,
      assinaturaDigital: value.assinaturaDigital || undefined,
      pacienteId: value.pacienteId!,
      medicoId: value.medicoId!,
      unidadeGestoraId: value.unidadeGestoraId!,
      itens: [{
        medicamentoId: value.medicamentoId!,
        dosagemPrescrita: value.dosagemPrescrita!,
        quantidade: Number(value.quantidade),
        posologia: value.posologia || undefined,
      }],
    };

    try {
      const saved = await firstValueFrom(
        this.receitaService.criarComImagem(request, image)
      );
      this.created.set(saved);
      this.toast.success('Receita cadastrada', 'O backend encaminhou a receita para análise.');
    } catch (error: unknown) {
      this.error.set(errorMessage(error, 'Não foi possível cadastrar a receita.'));
    } finally {
      this.saving.set(false);
    }
  }

  startAnother(): void {
    this.revokePreview();
    this.selectedFile.set(null);
    this.ocrText.set('');
    this.extracted.set(false);
    this.created.set(null);
    this.error.set('');
    this.form.reset({
      quantidade: 1,
      unidadeGestoraId: this.unitContext.selectedUnitId(),
    });
  }

  ngOnDestroy(): void {
    this.revokePreview();
  }

  private revokePreview(): void {
    const current = this.previewUrl();
    if (current) URL.revokeObjectURL(current);
    this.previewUrl.set(null);
  }

  private async sha256(file: File): Promise<string> {
    const digest = await crypto.subtle.digest('SHA-256', await file.arrayBuffer());
    return Array.from(new Uint8Array(digest), (byte) => byte.toString(16).padStart(2, '0')).join('');
  }
}

function extractCode(text: string): string | null {
  const match = text.match(/(?:c[oó]digo(?:\s+da)?\s+receita|n[ºo]?\s+da\s+receita)\s*[:#-]?\s*([A-Z0-9][A-Z0-9/-]{3,})/i);
  return match?.[1]?.slice(0, 64) ?? null;
}

function extractDates(text: string): { emissao: string | null; validade: string | null } {
  const normalized = text.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase();
  const matches = [...text.matchAll(/\b(\d{2})[./-](\d{2})[./-](\d{4})\b/g)];
  const toDate = (match: RegExpMatchArray | RegExpExecArray | undefined) =>
    match ? `${match[3]}-${match[2]}-${match[1]}` : null;

  const validityWord = Math.max(normalized.indexOf('validade'), normalized.indexOf('vencimento'));
  const validityIndex = validityWord >= 0
    ? matches.findIndex((match) => (match.index ?? -1) > validityWord)
    : -1;
  const validity = validityIndex >= 0 ? matches[validityIndex] : matches[1];
  const emission = matches.find((match) => match !== validity);
  const emissionDate = toDate(emission);
  return {
    emissao: emissionDate ? `${emissionDate}T12:00` : null,
    validade: toDate(validity),
  };
}

function errorMessage(error: unknown, fallback: string): string {
  if (typeof error === 'object' && error !== null && 'message' in error) {
    const message = (error as { message?: unknown }).message;
    if (typeof message === 'string' && message.trim()) return message;
  }
  return fallback;
}
