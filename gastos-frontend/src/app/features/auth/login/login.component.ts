import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { obtenerMensajeError } from '../../../core/utils/error.util';
import { validarTexto } from '../../../core/utils/validadores.util';
import { VerContrasenaComponent } from '../../../shared/components/ver-contrasena/ver-contrasena.component';
import { MarcoComponent } from '../marco/marco.component';

/** RF-02: inicio de sesión. */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MarcoComponent, VerContrasenaComponent],
  templateUrl: './login.component.html',
  styleUrl: '../formulario-acceso.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LoginComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly enviando = signal(false);
  readonly mensajeError = signal('');

  readonly formulario = inject(NonNullableFormBuilder).group({
    correo: [this.obtenerCorreoRegistrado(), validarTexto],
    contrasena: ['', Validators.required],
  });

  iniciarSesion(): void {
    this.mensajeError.set('');
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const { correo, contrasena } = this.formulario.getRawValue();
    this.enviando.set(true);
    this.authService
      .iniciarSesion({ correo: correo.trim(), contrasena })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => void this.router.navigateByUrl(this.authService.obtenerRutaInicial()),
        error: (error: HttpErrorResponse) => {
          this.mensajeError.set(obtenerMensajeError(error));
          this.formulario.controls.contrasena.reset();
          this.enviando.set(false);
        },
      });
  }

  /** Después del registro, el correo ya aparece escrito. */
  private obtenerCorreoRegistrado(): string {
    const correo: unknown = this.router.getCurrentNavigation()?.extras.state?.['correo'];
    return typeof correo === 'string' ? correo : '';
  }
}
