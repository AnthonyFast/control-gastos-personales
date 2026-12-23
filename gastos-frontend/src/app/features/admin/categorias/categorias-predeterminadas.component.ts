import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CategoriaResponse } from '../../../core/models/categoria.model';
import { NotificacionService } from '../../../core/services/notificacion.service';
import {
  CambioCategoria, CategoriaFormComponent,
} from '../../../shared/components/categoria-form/categoria-form.component';
import { IconoCategoriaComponent } from '../../../shared/components/icono-categoria/icono-categoria.component';
import { CategoriaPredeterminadaService } from '../categoria-predeterminada.service';

/** RF-06: el administrador crea, edita y desactiva las categorías que ven todos los usuarios. */
@Component({
  selector: 'app-categorias-predeterminadas',
  standalone: true,
  imports: [CategoriaFormComponent, IconoCategoriaComponent],
  templateUrl: './categorias-predeterminadas.component.html',
  styleUrl: './categorias-predeterminadas.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CategoriasPredeterminadasComponent {
  private readonly categoriaService = inject(CategoriaPredeterminadaService);
  private readonly notificacionService = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formulario = viewChild.required(CategoriaFormComponent);

  /** null mientras carga por primera vez. */
  readonly categorias = signal<CategoriaResponse[] | null>(null);
  readonly fallo = signal(false);
  readonly guardandoId = signal<number | null>(null);

  constructor() {
    this.cargar();
  }

  cargar(): void {
    this.fallo.set(false);
    this.categoriaService
      .listar()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: () => this.fallo.set(true),
      });
  }

  guardar({ id, datos }: CambioCategoria): void {
    const peticion = id === null ? this.categoriaService.crear(datos) : this.categoriaService.editar(id, datos);
    peticion.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: ({ nombre }) => {
        this.formulario().cerrar();
        this.notificacionService.mostrarExito(`Categoría «${nombre}» guardada`);
        this.cargar();
      },
      error: (error: HttpErrorResponse) => this.formulario().mostrarError(error),
    });
  }

  cambiarEstado(categoria: CategoriaResponse): void {
    this.guardandoId.set(categoria.id);
    this.categoriaService
      .cambiarEstado(categoria.id, !categoria.activa)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (actualizada) => {
          this.categorias.update(
            (lista) => lista?.map((actual) => (actual.id === actualizada.id ? actualizada : actual)) ?? null,
          );
          this.guardandoId.set(null);
          this.notificacionService.mostrarExito(
            `Categoría «${actualizada.nombre}» ${actualizada.activa ? 'activada' : 'desactivada'}`,
          );
        },
        error: () => this.guardandoId.set(null),
      });
  }
}
