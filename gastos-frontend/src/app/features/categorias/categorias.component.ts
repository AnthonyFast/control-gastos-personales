import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, computed, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { CategoriaResponse } from '../../core/models/categoria.model';
import { NotificacionService } from '../../core/services/notificacion.service';
import {
  CambioCategoria, CategoriaFormComponent,
} from '../../shared/components/categoria-form/categoria-form.component';
import { IconoCategoriaComponent } from '../../shared/components/icono-categoria/icono-categoria.component';
import { CategoriaService } from './categoria.service';
import { EliminarCategoriaComponent } from './eliminar-categoria/eliminar-categoria.component';

/** RF-07 a RF-09: categorías disponibles para el usuario, separadas por tipo. */
@Component({
  selector: 'app-categorias',
  standalone: true,
  imports: [CategoriaFormComponent, EliminarCategoriaComponent, IconoCategoriaComponent],
  templateUrl: './categorias.component.html',
  styleUrl: './categorias.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CategoriasComponent {
  private readonly categoriaService = inject(CategoriaService);
  private readonly notificacionService = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly formulario = viewChild.required(CategoriaFormComponent);

  /** null mientras carga por primera vez. */
  readonly categorias = signal<CategoriaResponse[] | null>(null);
  readonly fallo = signal(false);

  readonly grupos = computed(() => {
    const lista = this.categorias() ?? [];
    return [
      { titulo: 'Gastos', categorias: lista.filter(({ tipo }) => tipo === 'GASTO') },
      { titulo: 'Ingresos', categorias: lista.filter(({ tipo }) => tipo === 'INGRESO') },
    ];
  });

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

  avisarEliminada({ nombre }: CategoriaResponse): void {
    this.notificacionService.mostrarExito(`Categoría «${nombre}» eliminada`);
    this.cargar();
  }
}
