import { ChangeDetectionStrategy, Component } from '@angular/core';

/** Marco común de las pantallas públicas: el formulario centrado en la página. */
@Component({
  selector: 'app-marco',
  standalone: true,
  template: `
    <main>
      <p class="sistema">Control de gastos personales</p>
      <ng-content />
    </main>
  `,
  styleUrl: './marco.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MarcoComponent {}
