import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, ElementRef, inject, output, signal, viewChild } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoriaRequest, CategoriaResponse, TipoCategoria } from '../../../core/models/categoria.model';
import { marcarCamposConError } from '../../../core/utils/error.util';
import { validarTexto } from '../../../core/utils/validadores.util';
import { COLORES, ICONOS, OpcionCategoria } from './opciones-categoria';

export interface CambioCategoria {
  /** null si se crea una categoría nueva. */
  id: number | null;
  datos: CategoriaRequest;
}

/** Formulario para crear o editar una categoría. Lo usan el usuario y el administrador (RF-06 a RF-08). */
@Component({
  selector: 'app-categoria-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './categoria-form.component.html',
  styleUrl: './categoria-form.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CategoriaFormComponent {
  readonly guardar = output<CambioCategoria>();

  readonly categoria = signal<CategoriaResponse | null>(null);
  readonly guardando = signal(false);
  readonly colores = signal<OpcionCategoria[]>(COLORES);
  readonly iconos = signal<OpcionCategoria[]>(ICONOS);

  readonly formulario = inject(NonNullableFormBuilder).group({
    nombre: ['', [validarTexto, Validators.maxLength(40)]],
    tipo: ['GASTO' as TipoCategoria],
    color: [COLORES[0].valor],
    icono: [ICONOS[0].valor],
  });

  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  /** Sin categoría, abre el formulario vacío para crear una. */
  abrir(categoria: CategoriaResponse | null = null): void {
    this.categoria.set(categoria);
    this.guardando.set(false);
    this.formulario.reset(categoria ?? undefined);
    // Un color o ícono que no está en la lista se conserva como opción, para no perderlo al editar
    this.colores.set(this.incluirActual(COLORES, categoria?.color));
    this.iconos.set(this.incluirActual(ICONOS, categoria?.icono));
    this.dialogo().nativeElement.showModal();
  }

  cerrar(): void {
    this.dialogo().nativeElement.close();
  }

  mostrarError(error: HttpErrorResponse): void {
    this.guardando.set(false);
    marcarCamposConError(this.formulario, error);
  }

  enviar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const datos = this.formulario.getRawValue();
    this.guardando.set(true);
    this.guardar.emit({ id: this.categoria()?.id ?? null, datos: { ...datos, nombre: datos.nombre.trim() } });
  }

  obtenerErrorNombre(): string {
    const { errors, touched } = this.formulario.controls.nombre;
    if (!touched || !errors) {
      return '';
    }
    if (errors['servidor']) {
      return String(errors['servidor']);
    }
    return errors['required'] ? 'Ingrese el nombre de la categoría' : 'El nombre puede tener hasta 40 caracteres';
  }

  obtenerErrorTipo(): string {
    return String(this.formulario.controls.tipo.errors?.['servidor'] ?? '');
  }

  private incluirActual(opciones: OpcionCategoria[], actual?: string): OpcionCategoria[] {
    const existe = !actual || opciones.some((opcion) => opcion.valor === actual);
    return existe ? opciones : [{ valor: actual, texto: 'Actual' }, ...opciones];
  }
}
