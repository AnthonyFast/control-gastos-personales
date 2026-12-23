import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { NotificacionService } from '../../../core/services/notificacion.service';

@Component({
  selector: 'app-notificaciones',
  standalone: true,
  template: `
    <div class="lista" role="status" aria-live="polite">
      @for (notificacion of notificacionService.notificaciones(); track notificacion.id) {
        <div class="notificacion" [class.notificacion-error]="notificacion.tipo === 'error'">
          <span class="material-icons" aria-hidden="true">
            {{ notificacion.tipo === 'error' ? 'error' : 'check_circle' }}
          </span>
          <p>{{ notificacion.mensaje }}</p>
          <button type="button" aria-label="Cerrar mensaje" (click)="notificacionService.cerrar(notificacion.id)">
            <span class="material-icons" aria-hidden="true">close</span>
          </button>
        </div>
      }
    </div>
  `,
  styleUrl: './notificaciones.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class NotificacionesComponent {
  readonly notificacionService = inject(NotificacionService);
}
