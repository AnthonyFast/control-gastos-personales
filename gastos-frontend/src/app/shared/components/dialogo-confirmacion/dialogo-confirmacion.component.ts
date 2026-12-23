import { ChangeDetectionStrategy, Component, ElementRef, input, output, viewChild } from '@angular/core';

/** Pide confirmar una acción. Usa <dialog>, que atrapa el foco y se cierra con Escape. */
@Component({
  selector: 'app-dialogo-confirmacion',
  standalone: true,
  template: `
    <dialog #dialogo aria-labelledby="dialogo-titulo" aria-describedby="dialogo-mensaje">
      <h2 id="dialogo-titulo">{{ titulo() }}</h2>
      <p id="dialogo-mensaje">{{ mensaje() }}</p>
      <div class="acciones">
        <button type="button" class="boton boton-secundario" (click)="cerrar()">Cancelar</button>
        <button type="button" class="boton" (click)="aceptar()">{{ textoAceptar() }}</button>
      </div>
    </dialog>
  `,
  styleUrl: './dialogo-confirmacion.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class DialogoConfirmacionComponent {
  readonly titulo = input.required<string>();
  readonly mensaje = input.required<string>();
  readonly textoAceptar = input.required<string>();
  readonly confirmado = output<void>();

  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  abrir(): void {
    this.dialogo().nativeElement.showModal();
  }

  cerrar(): void {
    this.dialogo().nativeElement.close();
  }

  aceptar(): void {
    this.cerrar();
    this.confirmado.emit();
  }
}
