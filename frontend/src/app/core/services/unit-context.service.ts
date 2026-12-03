import { Injectable, inject, signal } from '@angular/core';
import { ReferenceDataService, LookupOption } from '../../features/receitas/services/reference-data.service';

@Injectable({ providedIn: 'root' })
export class UnitContextService {
  private readonly referenceDataService = inject(ReferenceDataService);

  private readonly unitsSignal = signal<LookupOption[]>([]);
  private readonly selectedUnitIdSignal = signal('');
  private readonly loadingSignal = signal(false);
  private readonly errorSignal = signal('');

  readonly units = this.unitsSignal.asReadonly();
  readonly selectedUnitId = this.selectedUnitIdSignal.asReadonly();
  readonly loading = this.loadingSignal.asReadonly();
  readonly error = this.errorSignal.asReadonly();

  load(): void {
    if (this.loadingSignal()) return;

    this.loadingSignal.set(true);
    this.errorSignal.set('');
    this.referenceDataService.unidadesDoUsuario().subscribe({
      next: (units) => {
        this.unitsSignal.set(units);
        const selected = units.some((unit) => unit.id === this.selectedUnitIdSignal())
          ? this.selectedUnitIdSignal()
          : units[0]?.id ?? '';
        this.selectedUnitIdSignal.set(selected);
        if (units.length === 0) {
          this.errorSignal.set('Sua conta não possui unidades gestoras autorizadas.');
        }
        this.loadingSignal.set(false);
      },
      error: () => {
        this.unitsSignal.set([]);
        this.selectedUnitIdSignal.set('');
        this.errorSignal.set('Não foi possível carregar suas unidades gestoras autorizadas.');
        this.loadingSignal.set(false);
      },
    });
  }

  select(unitId: string): void {
    if (this.unitsSignal().some((unit) => unit.id === unitId)) {
      this.selectedUnitIdSignal.set(unitId);
    }
  }

  clear(): void {
    this.unitsSignal.set([]);
    this.selectedUnitIdSignal.set('');
    this.errorSignal.set('');
    this.loadingSignal.set(false);
  }
}
