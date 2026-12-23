import { ChangeDetectionStrategy, Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { NotificacionesComponent } from './shared/components/notificaciones/notificaciones.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, NotificacionesComponent],
  template: `
    <router-outlet />
    <app-notificaciones />
  `,
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AppComponent {}
