import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';

/** Pantalla provisional a la que llega el usuario. El módulo 14.7 la reemplaza (RF-22 y RF-23). */
@Component({
  selector: 'app-panel',
  standalone: true,
  template: `
    <h1>Hola, {{ nombre() }}</h1>
    <p class="texto">Aquí verá sus ingresos, sus gastos y el saldo del mes.</p>
  `,
  styles: `
    .texto {
      margin-top: 0.5rem;
      color: var(--tinta-suave);
    }
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class PanelComponent {
  private readonly authService = inject(AuthService);
  readonly nombre = computed(() => this.authService.sesion()?.nombre ?? '');
}
