import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-spinner',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="spinner-overlay">
      <div class="spinner"></div>
      <span class="spinner-label">Carregando...</span>
    </div>
  `,
  styleUrl: './spinner.component.css',
})
export class SpinnerComponent {}
