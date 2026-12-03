import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [CommonModule],
  template: `
    <footer class="sp-footer">
      <div class="sp-footer-inner">
        <div class="sp-footer-brand">
          <div class="sp-brand-mark" aria-hidden="true">SP</div>
          <span class="sp-footer-name">Sys<span class="sp-accent">Protect</span></span>
        </div>
        <div class="sp-footer-copy">
          Prevenção e Detecção de Fraudes em Receitas Médicas.
        </div>
        <div class="sp-footer-version">v1.0.0</div>
      </div>
    </footer>
  `,
  styleUrl: './footer.component.css',
})
export class FooterComponent {}
