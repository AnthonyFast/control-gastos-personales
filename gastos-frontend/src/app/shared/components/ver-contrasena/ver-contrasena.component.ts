import { ChangeDetectionStrategy, Component, input, signal } from '@angular/core';

/** Botón con un ojo que muestra u oculta lo escrito en un campo de contraseña. */
@Component({
  selector: 'app-ver-contrasena',
  standalone: true,
  template: `
    @let texto = visible() ? 'Ocultar contraseña' : 'Mostrar contraseña';
    <button type="button" [title]="texto" [attr.aria-label]="texto" (click)="alternar()">
      <span class="material-icons" aria-hidden="true">{{ visible() ? 'visibility_off' : 'visibility' }}</span>
    </button>
  `,
  styleUrl: './ver-contrasena.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class VerContrasenaComponent {
  readonly campo = input.required<HTMLInputElement>();

  readonly visible = signal(false);

  alternar(): void {
    this.visible.update((visible) => !visible);
    this.campo().type = this.visible() ? 'text' : 'password';
  }
}
