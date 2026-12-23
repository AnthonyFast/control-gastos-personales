import { HttpErrorResponse } from '@angular/common/http';
import {
  ChangeDetectionStrategy, Component, computed, DestroyRef, ElementRef, inject, input, output, signal, viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { CategoriaResponse } from '../../../core/models/categoria.model';
import { obtenerCamposError, obtenerMensajeError } from '../../../core/utils/error.util';
import { CategoriaService } from '../categoria.service';

const EN_USO = 409;

/** RF-08: confirma la eliminación y, si la categoría está en uso, pide a cuál pasar sus registros. */
@Component({
  selector: 'app-eliminar-categoria',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './eliminar-categoria.component.html',
  styleUrl: './eliminar-categoria.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class EliminarCategoriaComponent {
  readonly categorias = input.required<CategoriaResponse[]>();
  readonly eliminada = output<CategoriaResponse>();

  private readonly categoriaService = inject(CategoriaService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  readonly categoria = signal<CategoriaResponse | null>(null);
  readonly pideReemplazo = signal(false);
  readonly eliminando = signal(false);
  readonly mensajeError = signal('');
  readonly formulario = inject(NonNullableFormBuilder).group({ reemplazo: ['', Validators.required] });

  readonly reemplazosPosibles = computed(() => {
    const actual = this.categoria();
    return this.categorias().filter(({ id, tipo }) => id !== actual?.id && tipo === actual?.tipo);
  });

  abrir(categoria: CategoriaResponse): void {
    this.categoria.set(categoria);
    this.pideReemplazo.set(false);
    this.eliminando.set(false);
    this.mensajeError.set('');
    this.formulario.reset();
    this.dialogo().nativeElement.showModal();
  }

  cerrar(): void {
    this.dialogo().nativeElement.close();
  }

  eliminar(): void {
    const categoria = this.categoria();
    if (!categoria) {
      return;
    }
    if (this.pideReemplazo() && this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    this.mensajeError.set('');
    this.eliminando.set(true);
    this.categoriaService
      .eliminar(categoria.id, this.pideReemplazo() ? Number(this.formulario.getRawValue().reemplazo) : undefined)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.cerrar();
          this.eliminada.emit(categoria);
        },
        error: (error: HttpErrorResponse) => this.tratarError(error),
      });
  }

  private tratarError(error: HttpErrorResponse): void {
    this.eliminando.set(false);
    if (error.status === EN_USO && !this.pideReemplazo()) {
      this.pideReemplazo.set(true);
    } else {
      this.mensajeError.set(obtenerCamposError(error)[0]?.mensaje ?? obtenerMensajeError(error));
    }
  }
}
