import { ChangeDetectionStrategy, Component, input } from '@angular/core';

/** Ícono de una categoría sobre su color. Es decorativo: el nombre siempre va escrito al lado. */
@Component({
  selector: 'app-icono-categoria',
  standalone: true,
  template: `<span class="material-icons" aria-hidden="true">{{ icono() }}</span>`,
  styles: `
    :host {
      display: inline-grid;
      flex: none;
      place-items: center;
      width: 2.75rem;
      height: 2.75rem;
      border-radius: 6px;
      color: var(--papel);
    }
  `,
  host: { '[style.background-color]': 'color()' },
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class IconoCategoriaComponent {
  readonly icono = input.required<string>();
  readonly color = input.required<string>();
}
