import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ReceitaService } from '../receitas/services/receita.service';
import {
  ReceitaResponse,
  SituacaoAnalise,
  SITUACAO_ANALISE_LABELS,
} from '../receitas/models/receita.models';
import {
  AnalysisService,
  IaProcessamentoStatus,
  ReceitaImagemStatus,
} from './analysis.service';

const SITUACOES_PENDENTES: SituacaoAnalise[] = ['FRAUDE_A_CONFIRMAR', 'SUSPEITA'];

@Component({
  selector: 'app-analysis-page',
  imports: [CommonModule, RouterLink],
  template: `
    <main class="analysis-page">
      <header class="page-heading">
        <div>
          <span class="eyebrow">SysProtect · revisão humana</span>
          <h1>Análises de receitas</h1>
          <p>Consulte o OCR, o resultado estruturado do Gemini e revise os casos sinalizados.</p>
        </div>
        <button class="btn btn-outline-primary" type="button" (click)="load()" [disabled]="loading()">
          Atualizar lista
        </button>
      </header>

      <div *ngIf="listError()" class="alert alert-danger" role="alert">{{ listError() }}</div>
      <div *ngIf="detailError()" class="alert alert-warning" role="status">{{ detailError() }}</div>

      <section class="filter-row">
        <label for="analysis-status" class="form-label">Casos para revisão</label>
        <select
          id="analysis-status"
          class="form-select"
          [value]="situation()"
          (change)="changeSituation($event)"
        >
          <option value="FRAUDE_A_CONFIRMAR">{{ situationLabels.FRAUDE_A_CONFIRMAR }}</option>
          <option value="SUSPEITA">{{ situationLabels.SUSPEITA }}</option>
        </select>
      </section>

      <div *ngIf="loading()" class="alert alert-info" role="status">Carregando receitas sinalizadas…</div>
      <section class="analysis-layout" *ngIf="!loading()">
        <div class="card">
          <div class="card-header d-flex justify-content-between align-items-center">
            <strong>{{ situationLabels[situation()] }}</strong>
            <span class="badge text-bg-secondary">{{ total() }}</span>
          </div>
          <div class="list-group list-group-flush">
            @for (receita of receitas(); track receita.id) {
              <button
                type="button"
                class="list-group-item list-group-item-action"
                [class.active]="selected()?.id === receita.id"
                (click)="select(receita)"
              >
                <span class="d-flex justify-content-between gap-2">
                  <strong>{{ receita.codigoReceita }}</strong>
                  <small>{{ receita.descricaoSituacao }}</small>
                </span>
                <small>{{ receita.paciente.nome }} · {{ receita.medico.nome }}</small>
              </button>
            } @empty {
              <div class="list-group-item text-secondary py-4">
                Não há receitas nesta situação aguardando revisão.
              </div>
            }
          </div>
          <div class="card-footer d-flex justify-content-between align-items-center">
            <button type="button" class="btn btn-sm btn-outline-secondary" (click)="changePage(-1)" [disabled]="page() === 0">
              Anterior
            </button>
            <small>Página {{ page() + 1 }} de {{ totalPages() || 1 }}</small>
            <button
              type="button"
              class="btn btn-sm btn-outline-secondary"
              (click)="changePage(1)"
              [disabled]="page() + 1 >= totalPages()"
            >
              Próxima
            </button>
          </div>
        </div>

        <section class="card detail-card" *ngIf="selected() as receita">
          <div class="card-header d-flex justify-content-between align-items-center gap-2">
            <div>
              <strong>Receita {{ receita.codigoReceita }}</strong>
              <div class="small text-secondary">{{ receita.descricaoSituacao }}</div>
            </div>
            <button
              type="button"
              class="btn btn-sm btn-outline-primary"
              (click)="refreshDetails()"
              [disabled]="detailLoading()"
            >
              Atualizar
            </button>
          </div>

          <div class="card-body">
            <div *ngIf="detailLoading()" class="alert alert-info">Consultando OCR e processamento de IA…</div>

            <section class="mb-4">
              <h2 class="h6">Processamento Gemini</h2>
              <ng-container *ngIf="iaStatus() as ia; else noIa">
                <dl class="status-grid">
                  <div><dt>Status</dt><dd>{{ ia.status }}</dd></div>
                  <div><dt>Tentativas</dt><dd>{{ ia.tentativas }}</dd></div>
                  <div *ngIf="ia.resultado"><dt>Confiança</dt><dd>{{ ia.resultado.confianca | percent:'1.0-1' }}</dd></div>
                </dl>
                <p *ngIf="ia.erro" class="alert alert-danger">{{ ia.erro }}</p>
                <ng-container *ngIf="ia.resultado as resultado">
                  <p>{{ resultado.mensagem }}</p>
                  <div *ngIf="resultado.fraudes.length; else noEvidence">
                    <h3 class="h6">Evidências sinalizadas</h3>
                    <article *ngFor="let evidence of resultado.fraudes" class="evidence">
                      <strong>{{ evidence.codigo }} · severidade {{ evidence.severidade }}/5</strong>
                      <p class="mb-1">{{ evidence.descricao }}</p>
                      <small>{{ evidence.evidencia }}</small>
                    </article>
                  </div>
                  <ng-template #noEvidence><p class="text-secondary">Nenhuma evidência foi retornada.</p></ng-template>
                </ng-container>
              </ng-container>
              <ng-template #noIa><p class="text-secondary">Ainda não há resultado de IA para esta receita.</p></ng-template>
            </section>

            <section class="mb-4">
              <h2 class="h6">Texto extraído pelo OCR</h2>
              <pre class="ocr-text" *ngIf="imageStatus()?.textoOcr; else noOcr">{{ imageStatus()?.textoOcr }}</pre>
              <ng-template #noOcr>
                <p class="text-secondary">
                  {{ imageStatus()?.status === 'ERRO' ? 'O processamento da imagem falhou.' : 'OCR não disponível para esta receita.' }}
                </p>
              </ng-template>
              <p *ngIf="imageStatus()?.erro" class="text-danger small">{{ imageStatus()?.erro }}</p>
            </section>

            <div class="review-actions">
              <a class="btn btn-outline-secondary" [routerLink]="['/receitas', receita.id]">Abrir receita</a>
              <button
                type="button"
                class="btn btn-danger"
                (click)="decide(receita, 'FRAUDE_CONFIRMADA')"
                [disabled]="savingDecision()"
              >
                Confirmar fraude
              </button>
              <button
                type="button"
                class="btn btn-outline-success"
                (click)="decide(receita, 'FALSO_POSITIVO')"
                [disabled]="savingDecision()"
              >
                Marcar falso positivo
              </button>
            </div>
            <p class="small text-secondary mt-2 mb-0">
              A classificação automática é apenas triagem; a confirmação é uma decisão do operador.
            </p>
          </div>
        </section>
      </section>
    </main>
  `,
  styles: [`
    :host { display: block; }
    .analysis-page { display: flex; flex-direction: column; gap: 1rem; }
    .page-heading { display: flex; justify-content: space-between; align-items: flex-start; gap: 1rem; }
    .page-heading h1 { margin: 0.2rem 0; }
    .page-heading p { color: #64748b; margin: 0; }
    .eyebrow { color: #64748b; font-size: 0.75rem; text-transform: uppercase; letter-spacing: 0.06em; }
    .filter-row { display: flex; align-items: center; gap: 1rem; max-width: 32rem; }
    .filter-row .form-label { margin: 0; white-space: nowrap; }
    .analysis-layout { display: grid; grid-template-columns: minmax(18rem, 0.8fr) minmax(0, 1.5fr); gap: 1rem; align-items: start; }
    .list-group-item { text-align: left; }
    .list-group-item small { display: block; margin-top: 0.25rem; }
    .detail-card { min-width: 0; }
    .status-grid { display: flex; gap: 1.5rem; flex-wrap: wrap; margin-bottom: 0.5rem; }
    .status-grid dt { color: #64748b; font-size: 0.75rem; }
    .status-grid dd { margin: 0; font-weight: 600; }
    .evidence { border-left: 3px solid #f59e0b; background: #fffbeb; padding: 0.75rem; margin: 0.5rem 0; }
    .ocr-text { max-height: 20rem; overflow: auto; white-space: pre-wrap; overflow-wrap: anywhere; padding: 0.75rem; background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 0.375rem; }
    .review-actions { display: flex; gap: 0.5rem; flex-wrap: wrap; }
    @media (max-width: 900px) { .analysis-layout { grid-template-columns: 1fr; } }
    @media (max-width: 560px) { .page-heading { flex-direction: column; } .filter-row { align-items: flex-start; flex-direction: column; } }
  `],
})
export class AnalysisPageComponent implements OnInit, OnDestroy {
  private readonly receitaService = inject(ReceitaService);
  private readonly analysisService = inject(AnalysisService);
  private pollingHandle?: number;

  protected readonly situationLabels = SITUACAO_ANALISE_LABELS;
  protected readonly situation = signal<SituacaoAnalise>('FRAUDE_A_CONFIRMAR');
  protected readonly receitas = signal<ReceitaResponse[]>([]);
  protected readonly selected = signal<ReceitaResponse | null>(null);
  protected readonly iaStatus = signal<IaProcessamentoStatus | null>(null);
  protected readonly imageStatus = signal<ReceitaImagemStatus | null>(null);
  protected readonly page = signal(0);
  protected readonly total = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly loading = signal(false);
  protected readonly detailLoading = signal(false);
  protected readonly savingDecision = signal(false);
  protected readonly listError = signal('');
  protected readonly detailError = signal('');

  async ngOnInit(): Promise<void> {
    await this.load();
  }

  ngOnDestroy(): void {
    this.stopPolling();
  }

  protected async load(): Promise<void> {
    this.loading.set(true);
    this.listError.set('');
    this.stopPolling();
    try {
      const result = await firstValueFrom(this.receitaService.listar(
        { page: this.page(), size: 25, sort: 'dataEmissao,desc' },
        { situacaoAnalise: this.situation() },
      ));
      this.receitas.set(result.content ?? []);
      this.total.set(result.totalElements ?? 0);
      this.totalPages.set(result.totalPages ?? 0);
      const selectedId = this.selected()?.id;
      const nextSelected = result.content.find((receita) => receita.id === selectedId)
        ?? result.content[0]
        ?? null;
      this.selected.set(nextSelected);
      if (nextSelected) await this.loadDetails(nextSelected, true);
      else {
        this.iaStatus.set(null);
        this.imageStatus.set(null);
      }
    } catch (error: unknown) {
      this.listError.set(readError(error, 'Não foi possível carregar as receitas sinalizadas.'));
    } finally {
      this.loading.set(false);
    }
  }

  protected async select(receita: ReceitaResponse): Promise<void> {
    this.selected.set(receita);
    await this.loadDetails(receita, true);
  }

  protected async refreshDetails(): Promise<void> {
    const receita = this.selected();
    if (receita) await this.loadDetails(receita, true);
  }

  protected async changeSituation(event: Event): Promise<void> {
    const value = (event.target as HTMLSelectElement).value as SituacaoAnalise;
    if (!SITUACOES_PENDENTES.includes(value)) return;
    this.situation.set(value);
    this.page.set(0);
    this.selected.set(null);
    await this.load();
  }

  protected async changePage(offset: number): Promise<void> {
    const nextPage = this.page() + offset;
    if (nextPage < 0 || nextPage >= this.totalPages()) return;
    this.page.set(nextPage);
    this.selected.set(null);
    await this.load();
  }

  protected async decide(receita: ReceitaResponse, situacaoAnalise: SituacaoAnalise): Promise<void> {
    this.savingDecision.set(true);
    this.detailError.set('');
    try {
      await firstValueFrom(this.receitaService.atualizarSituacao(receita.id, { situacaoAnalise }));
      this.selected.set(null);
      await this.load();
    } catch (error: unknown) {
      this.detailError.set(readError(error, 'Não foi possível registrar a decisão do operador.'));
    } finally {
      this.savingDecision.set(false);
    }
  }

  private async loadDetails(receita: ReceitaResponse, showLoading: boolean): Promise<void> {
    this.detailError.set('');
    if (showLoading) this.detailLoading.set(true);
    const [iaResult, imageResult] = await Promise.allSettled([
      firstValueFrom(this.analysisService.consultarIaPorReceita(receita.id)),
      firstValueFrom(this.analysisService.consultarImagem(receita.id)),
    ]);

    this.iaStatus.set(iaResult.status === 'fulfilled' ? iaResult.value : null);
    this.imageStatus.set(imageResult.status === 'fulfilled' ? imageResult.value : null);
    const errors = [iaResult, imageResult]
      .filter((result): result is PromiseRejectedResult => result.status === 'rejected')
      .map((result) => result.reason)
      .filter((error) => !isNotFound(error));
    if (errors.length) {
      this.detailError.set(readError(errors[0], 'Não foi possível carregar os detalhes da análise.'));
    }
    this.detailLoading.set(false);

    if (this.iaStatus()?.status === 'PENDENTE' || this.iaStatus()?.status === 'PROCESSANDO') {
      this.startPolling(receita);
    } else {
      this.stopPolling();
    }
  }

  private startPolling(receita: ReceitaResponse): void {
    this.stopPolling();
    this.pollingHandle = window.setInterval(() => {
      if (this.selected()?.id === receita.id) void this.loadDetails(receita, false);
      else this.stopPolling();
    }, 5000);
  }

  private stopPolling(): void {
    if (this.pollingHandle !== undefined) {
      window.clearInterval(this.pollingHandle);
      this.pollingHandle = undefined;
    }
  }
}

function isNotFound(error: unknown): boolean {
  return error instanceof HttpErrorResponse && error.status === 404;
}

function readError(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error;
    if (typeof body === 'object' && body !== null && 'message' in body
      && typeof body.message === 'string' && body.message.trim()) {
      return body.message;
    }
  }
  if (typeof error === 'object' && error !== null && 'message' in error
    && typeof error.message === 'string' && error.message.trim()) {
    return error.message;
  }
  return fallback;
}
