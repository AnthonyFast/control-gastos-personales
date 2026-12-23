import { DatePipe } from '@angular/common';
import { ChangeDetectionStrategy, Component, computed, DestroyRef, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { catchError, debounceTime, EMPTY, map, merge, startWith, Subject, switchMap } from 'rxjs';
import { UsuarioResponse } from '../../../core/models/usuario.model';
import { AuthService } from '../../../core/services/auth.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import {
  DialogoConfirmacionComponent,
} from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion.component';
import { UsuarioService } from '../usuario.service';

const ESPERA_BUSQUEDA_MS = 300;

/** RF-05: el administrador busca usuarios y los activa o desactiva, sin ver sus datos financieros. */
@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [DatePipe, ReactiveFormsModule, DialogoConfirmacionComponent],
  templateUrl: './usuarios.component.html',
  styleUrl: './usuarios.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class UsuariosComponent {
  private readonly usuarioService = inject(UsuarioService);
  private readonly authService = inject(AuthService);
  private readonly notificacionService = inject(NotificacionService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialogo = viewChild.required(DialogoConfirmacionComponent);
  private readonly recargar = new Subject<void>();

  readonly buscar = inject(NonNullableFormBuilder).control('');
  /** null mientras carga por primera vez. */
  readonly usuarios = signal<UsuarioResponse[] | null>(null);
  readonly fallo = signal(false);
  readonly guardandoId = signal<number | null>(null);
  readonly seleccionado = signal<UsuarioResponse | null>(null);
  readonly miId = computed(() => this.authService.sesion()?.usuarioId);

  constructor() {
    merge(this.buscar.valueChanges.pipe(debounceTime(ESPERA_BUSQUEDA_MS)), this.recargar)
      .pipe(
        startWith(null),
        map(() => this.buscar.value.trim()),
        switchMap((texto) => {
          this.fallo.set(false);
          return this.usuarioService.listar(texto).pipe(
            catchError(() => {
              this.fallo.set(true);
              return EMPTY;
            }),
          );
        }),
        takeUntilDestroyed(),
      )
      .subscribe((usuarios) => this.usuarios.set(usuarios));
  }

  reintentar(): void {
    this.recargar.next();
  }

  /** Activar se hace de inmediato; desactivar pide confirmación, porque deja al usuario sin acceso. */
  solicitarCambio(usuario: UsuarioResponse): void {
    this.seleccionado.set(usuario);
    if (usuario.activo) {
      this.dialogo().abrir();
    } else {
      this.cambiarEstado();
    }
  }

  cambiarEstado(): void {
    const usuario = this.seleccionado();
    if (!usuario) {
      return;
    }
    this.guardandoId.set(usuario.id);
    this.usuarioService
      .cambiarEstado(usuario.id, !usuario.activo)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (actualizado) => {
          this.usuarios.update(
            (lista) => lista?.map((actual) => (actual.id === actualizado.id ? actualizado : actual)) ?? null,
          );
          this.guardandoId.set(null);
          this.notificacionService.mostrarExito(
            `${actualizado.nombre}: cuenta ${actualizado.activo ? 'activada' : 'desactivada'}`,
          );
        },
        error: () => this.guardandoId.set(null),
      });
  }
}
