import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { EnumCatalog, EnumCatalogService, EnumOption } from './enum-catalog.service';
import {
  CatalogAdminService,
  CatalogKey,
  CatalogPayload,
  CatalogPayloadValue,
  CatalogRow,
} from './catalog-admin.service';

interface CatalogField {
  key: string;
  label: string;
  kind: 'text' | 'date' | 'number' | 'textarea' | 'boolean';
  required?: boolean;
  readFrom?: string;
  writeTo?: string;
  reference?: CatalogKey;
  enumKey?: keyof EnumCatalog;
  options?: ReadonlyArray<{ value: string; label: string }>;
  defaultValue?: string;
}

interface CatalogConfig {
  title: string;
  description: string;
  resource: CatalogKey;
  fields: CatalogField[];
}

const CONFIGS: Record<CatalogKey, CatalogConfig> = {
  pacientes: {
    title: 'Pacientes',
    description: 'Consulte e mantenha os cadastros de pacientes.',
    resource: 'pacientes',
    fields: [
      { key: 'nome', label: 'Nome completo', kind: 'text', required: true },
      { key: 'cpf', label: 'CPF (11 dígitos)', kind: 'text', required: true },
      { key: 'dataNascimento', label: 'Data de nascimento', kind: 'date', required: true },
      { key: 'ativo', label: 'Ativo', kind: 'boolean', defaultValue: 'true' },
    ],
  },
  medicos: {
    title: 'Médicos',
    description: 'Consulte e mantenha o cadastro dos profissionais de saúde.',
    resource: 'medicos',
    fields: [
      { key: 'nome', label: 'Nome completo', kind: 'text', required: true },
      { key: 'crm', label: 'CRM', kind: 'text', required: true },
      { key: 'ufCrm', label: 'UF do CRM', kind: 'text', required: true },
      { key: 'especialidade', label: 'Especialidade', kind: 'text' },
      { key: 'crmAtivo', label: 'CRM ativo', kind: 'boolean', defaultValue: 'true' },
    ],
  },
  medicamentos: {
    title: 'Medicamentos',
    description: 'Mantenha o catálogo de medicamentos utilizados nas receitas.',
    resource: 'medicamentos',
    fields: [
      { key: 'nome', label: 'Nome', kind: 'text', required: true },
      { key: 'codigoAnvisa', label: 'Código ANVISA', kind: 'text' },
      { key: 'principioAtivo', label: 'Princípio ativo', kind: 'text', required: true },
      { key: 'dosagemMaximaDiaria', label: 'Dosagem máxima diária', kind: 'number' },
      { key: 'unidadeMedida', label: 'Unidade de medida', kind: 'text' },
      { key: 'controlado', label: 'Medicamento controlado', kind: 'boolean', defaultValue: 'false' },
      { key: 'ativo', label: 'Ativo', kind: 'boolean', defaultValue: 'true' },
    ],
  },
  'unidades-gestoras': {
    title: 'Unidades gestoras',
    description: 'Mantenha as unidades responsáveis pelo controle das receitas.',
    resource: 'unidades-gestoras',
    fields: [
      { key: 'codigo', label: 'Código', kind: 'text', required: true },
      { key: 'nome', label: 'Nome', kind: 'text', required: true },
      { key: 'descricao', label: 'Descrição', kind: 'textarea' },
      { key: 'ativo', label: 'Ativa', kind: 'boolean', defaultValue: 'true' },
    ],
  },
  'tipos-fraude': {
    title: 'Tipos de fraude',
    description: 'Configure categorias e severidades utilizadas na análise.',
    resource: 'tipos-fraude',
    fields: [
      {
        key: 'codigo',
        label: 'Categoria',
        kind: 'text',
        required: true,
        enumKey: 'categoriasFraude',
      },
      { key: 'descricao', label: 'Descrição', kind: 'textarea', required: true },
      { key: 'severidade', label: 'Severidade (1 a 5)', kind: 'number', required: true, defaultValue: '1' },
    ],
  },
  'taloes-ativos': {
    title: 'Talões ativos',
    description: 'Gerencie faixas ativas de talões por unidade gestora.',
    resource: 'taloes-ativos',
    fields: [
      { key: 'unidadeGestoraId', label: 'Unidade gestora', kind: 'text', required: true, reference: 'unidades-gestoras', readFrom: 'unidadeGestora.id' },
      { key: 'serie', label: 'Série', kind: 'text', required: true },
      { key: 'numeracaoInicial', label: 'Numeração inicial', kind: 'number', required: true },
      { key: 'numeracaoFinal', label: 'Numeração final', kind: 'number', required: true },
      { key: 'observacao', label: 'Observação', kind: 'textarea' },
    ],
  },
  'taloes-suspensos': {
    title: 'Talões suspensos',
    description: 'Consulte e registre faixas de talões suspensos.',
    resource: 'taloes-suspensos',
    fields: [
      { key: 'unidadeGestoraId', label: 'Unidade gestora', kind: 'text', required: true, reference: 'unidades-gestoras', readFrom: 'unidadeGestora.id' },
      { key: 'serie', label: 'Série', kind: 'text', required: true },
      { key: 'numeracaoInicial', label: 'Numeração inicial', kind: 'number', required: true },
      { key: 'numeracaoFinal', label: 'Numeração final', kind: 'number', required: true },
      { key: 'observacao', label: 'Observação', kind: 'textarea' },
    ],
  },
  'condicoes-teste': {
    title: 'Condições de teste',
    description: 'Configure condições para identificar categorias de fraude.',
    resource: 'condicoes-teste',
    fields: [
      { key: 'tipoFraudeId', label: 'Tipo de fraude', kind: 'text', required: true, reference: 'tipos-fraude' },
      { key: 'campoAlvo', label: 'Campo alvo', kind: 'text', required: true },
      { key: 'operador', label: 'Operador', kind: 'text', required: true },
      { key: 'valorEsperado', label: 'Valor esperado', kind: 'text', required: true },
      { key: 'ativa', label: 'Ativa', kind: 'boolean', defaultValue: 'true' },
    ],
  },
  'cenarios-teste': {
    title: 'Cenários de teste',
    description: 'Cadastre entradas simuladas para validar as regras configuradas.',
    resource: 'cenarios-teste',
    fields: [
      { key: 'condicaoTesteId', label: 'Condição de teste', kind: 'text', required: true, reference: 'condicoes-teste' },
      { key: 'nome', label: 'Nome', kind: 'text', required: true },
      { key: 'entradaSimulada', label: 'Entrada simulada', kind: 'text', required: true },
      { key: 'fraudeEsperada', label: 'Fraude esperada', kind: 'boolean', defaultValue: 'false' },
    ],
  },
};

@Component({
  selector: 'app-admin-catalog-page',
  imports: [CommonModule, FormsModule],
  template: `
    <main class="container-fluid py-3">
      <header class="d-flex flex-wrap justify-content-between align-items-start gap-3 mb-4">
        <div>
          <h1 class="h3 mb-1">{{ config.title }}</h1>
          <p class="text-secondary mb-0">{{ config.description }}</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="novo()">Novo cadastro</button>
      </header>

      @if (error()) {
        <div class="alert alert-danger" role="alert">{{ error() }}</div>
      }
      @if (loading()) {
        <div class="alert alert-info">Carregando dados…</div>
      } @else {
        <div class="table-responsive card">
          <table class="table table-striped table-hover align-middle mb-0">
            <thead>
              <tr>
                @for (field of config.fields; track field.key) {
                  <th scope="col">{{ field.label }}</th>
                }
                <th scope="col">Ações</th>
              </tr>
            </thead>
            <tbody>
              @for (row of rows(); track row.id) {
                <tr>
                  @for (field of config.fields; track field.key) {
                    <td>{{ displayValue(row, field) }}</td>
                  }
                  <td><button class="btn btn-sm btn-outline-primary" (click)="editar(row)">Editar</button></td>
                </tr>
              } @empty {
                <tr><td class="text-center text-secondary py-4" [attr.colspan]="config.fields.length + 1">Nenhum registro encontrado.</td></tr>
              }
            </tbody>
          </table>
        </div>
      }

      @if (editing()) {
        <section class="card mt-4">
          <div class="card-header d-flex justify-content-between align-items-center">
            <h2 class="h5 mb-0">{{ editingId() ? 'Editar cadastro' : 'Novo cadastro' }}</h2>
            <button type="button" class="btn-close" aria-label="Fechar" (click)="cancelar()"></button>
          </div>
          <form class="card-body" (ngSubmit)="salvar()">
            <div class="row g-3">
              @for (field of config.fields; track field.key) {
                <div class="col-12 col-md-6">
                  <label class="form-label" [for]="field.key">{{ field.label }}</label>
                  @if (field.kind === 'boolean' || field.options || field.enumKey || field.reference) {
                    <select class="form-select" [id]="field.key" [name]="field.key"
                      [ngModel]="draft()[field.key] ?? ''"
                      (ngModelChange)="setField(field.key, $event)"
                      [required]="field.required ?? false">
                      <option value="">Selecione</option>
                      @for (choice of choices(field); track choice.value) {
                        <option [value]="choice.value">{{ choice.label }}</option>
                      }
                    </select>
                  } @else if (field.kind === 'textarea') {
                    <textarea class="form-control" rows="2" [id]="field.key" [name]="field.key"
                      [ngModel]="draft()[field.key] ?? ''"
                      (ngModelChange)="setField(field.key, $event)"
                      [required]="field.required ?? false"></textarea>
                  } @else {
                    <input class="form-control" [type]="field.kind" [id]="field.key" [name]="field.key"
                      [ngModel]="draft()[field.key] ?? ''"
                      (ngModelChange)="setField(field.key, $event)"
                      [required]="field.required ?? false">
                  }
                </div>
              }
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
export class AdminCatalogPageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(CatalogAdminService);
  private readonly enumCatalogService = inject(EnumCatalogService);

  protected readonly config = this.readConfig();
  protected readonly rows = signal<CatalogRow[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly editing = signal(false);
  protected readonly editingId = signal<string | null>(null);
  protected readonly draft = signal<Record<string, string>>({});
  private readonly references = signal<Partial<Record<CatalogKey, CatalogRow[]>>>({});
  private readonly enumOptions = signal<Partial<EnumCatalog>>({});

  async ngOnInit(): Promise<void> {
    await Promise.all([this.loadRows(), this.loadReferences(), this.loadEnums()]);
  }

  protected displayValue(row: CatalogRow, field: CatalogField): string {
    const raw = this.readPath(row, field.readFrom ?? field.key);
    if (field.kind === 'boolean') return raw === true ? 'Sim' : raw === false ? 'Não' : '';
    if (field.options) return field.options.find((option) => option.value === String(raw))?.label ?? String(raw ?? '');
    if (field.enumKey) {
      return this.enumChoice(field.enumKey, String(raw ?? ''))?.descricao ?? String(raw ?? '');
    }
    if (field.reference && raw != null) {
      const option = (this.references()[field.reference] ?? []).find((item) => item.id === String(raw));
      return option ? this.referenceLabel(option) : String(raw);
    }
    return raw == null ? '' : String(raw);
  }

  protected choices(field: CatalogField): Array<{ value: string; label: string }> {
    if (field.kind === 'boolean') {
      return [{ value: 'true', label: 'Sim' }, { value: 'false', label: 'Não' }];
    }
    if (field.options) return [...field.options];
    if (field.enumKey) {
      return (this.enumOptions()[field.enumKey] ?? []).map((option) => ({
        value: option.codigo,
        label: option.descricao,
      }));
    }
    if (field.reference) {
      return (this.references()[field.reference] ?? []).map((item) => ({
        value: item.id,
        label: this.referenceLabel(item),
      }));
    }
    return [];
  }

  protected novo(): void {
    this.editingId.set(null);
    this.draft.set(Object.fromEntries(
      this.config.fields.map((field) => [field.key, field.defaultValue ?? '']),
    ));
    this.error.set('');
    this.editing.set(true);
  }

  protected editar(row: CatalogRow): void {
    this.editingId.set(row.id);
    const values: Record<string, string> = {};
    for (const field of this.config.fields) {
      const value = this.readPath(row, field.readFrom ?? field.key);
      values[field.key] = value == null ? '' : String(value);
    }
    this.draft.set(values);
    this.error.set('');
    this.editing.set(true);
  }

  protected setField(key: string, value: string): void {
    this.draft.update((current) => ({ ...current, [key]: value }));
  }

  protected cancelar(): void {
    this.editing.set(false);
    this.editingId.set(null);
    this.error.set('');
  }

  protected async salvar(): Promise<void> {
    const values = this.draft();
    const missing = this.config.fields.find((field) => field.required && !values[field.key]?.trim());
    if (missing) {
      this.error.set(`Preencha o campo obrigatório "${missing.label}".`);
      return;
    }

    const payload: CatalogPayload = {};
    for (const field of this.config.fields) {
      const raw = values[field.key] ?? '';
      let value: CatalogPayloadValue;
      if (field.kind === 'boolean') {
        value = raw === '' ? null : raw === 'true';
      } else if (field.kind === 'number') {
        value = raw === '' ? null : Number(raw);
      } else {
        value = raw.trim() === '' ? null : raw.trim();
      }
      payload[field.writeTo ?? field.key] = value;
    }

    this.saving.set(true);
    this.error.set('');
    try {
      const id = this.editingId();
      if (id) {
        await firstValueFrom(this.service.atualizar(this.config.resource, id, payload));
      } else {
        await firstValueFrom(this.service.criar(this.config.resource, payload));
      }
      this.cancelar();
      await this.loadRows();
    } catch (error: unknown) {
      this.error.set(readError(error, 'Não foi possível salvar o cadastro.'));
    } finally {
      this.saving.set(false);
    }
  }

  private async loadRows(): Promise<void> {
    this.loading.set(true);
    try {
      const page = await firstValueFrom(this.service.listar(this.config.resource));
      this.rows.set(page.content);
    } catch (error: unknown) {
      this.error.set(readError(error, 'Não foi possível carregar os cadastros.'));
    } finally {
      this.loading.set(false);
    }
  }

  private async loadReferences(): Promise<void> {
    const resources = [...new Set(
      this.config.fields.flatMap((field) => field.reference ? [field.reference] : []),
    )];
    for (const resource of resources) {
      try {
        const page = await firstValueFrom(this.service.listar(resource));
        this.references.update((current) => ({ ...current, [resource]: page.content }));
      } catch (error: unknown) {
        this.error.set(readError(error, 'Não foi possível carregar as opções de referência.'));
      }
    }
  }

  private async loadEnums(): Promise<void> {
    const enumKeys = this.config.fields.flatMap((field) => field.enumKey ? [field.enumKey] : []);
    if (enumKeys.length === 0) return;
    try {
      this.enumOptions.set(await firstValueFrom(this.enumCatalogService.listar()));
    } catch (error: unknown) {
      this.error.set(readError(error, 'Não foi possível carregar as descrições das opções.'));
    }
  }

  private enumChoice(key: keyof EnumCatalog, code: string): EnumOption | undefined {
    return (this.enumOptions()[key] ?? []).find((option) => option.codigo === code);
  }

  private readConfig(): CatalogConfig {
    const key = this.route.snapshot.data['catalog'];
    if (isCatalogKey(key)) return CONFIGS[key];
    throw new Error('Configuração do catálogo inválida na rota.');
  }

  private readPath(row: CatalogRow, path: string): unknown {
    let value: unknown = row;
    for (const segment of path.split('.')) {
      if (!isRecord(value) || !(segment in value)) return null;
      value = value[segment];
    }
    return value;
  }

  private referenceLabel(row: CatalogRow): string {
    for (const key of ['label', 'nome', 'descricao', 'campoAlvo', 'codigo']) {
      const value = row[key];
      if (typeof value === 'string' && value.trim()) return value;
    }
    return row.id;
  }
}

function isCatalogKey(value: unknown): value is CatalogKey {
  return typeof value === 'string' && Object.prototype.hasOwnProperty.call(CONFIGS, value);
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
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
