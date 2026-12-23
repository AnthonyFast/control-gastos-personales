import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { NotificacionService } from '../../../core/services/notificacion.service';
import { marcarCamposConError, obtenerMensajeError } from '../../../core/utils/error.util';
import { validarContrasena, validarCorreo, validarTexto } from '../../../core/utils/validadores.util';
import { VerContrasenaComponent } from '../../../shared/components/ver-contrasena/ver-contrasena.component';
import { MarcoComponent } from '../marco/marco.component';

type Campo = 'nombre' | 'correo' | 'contrasena' | 'confirmacionContrasena';

const MENSAJES: Record<Campo, Record<string, string>> = {
  nombre: {
    required: 'Ingrese su nombre completo',
    maxlength: 'El nombre puede tener hasta 100 caracteres',
  },
  correo: {
    required: 'Ingrese su correo electrónico',
    pattern: 'Ingrese un correo válido, por ejemplo nombre@correo.com',
    maxlength: 'El correo puede tener hasta 120 caracteres',
  },
  contrasena: {
    required: 'Ingrese una contraseña',
    pattern: 'Use al menos 8 caracteres, con letras y números',
  },
  confirmacionContrasena: {
    required: 'Repita la contraseña',
  },
};

function validarCoincidencia(formulario: AbstractControl): ValidationErrors | null {
  const coincide = formulario.get('contrasena')?.value === formulario.get('confirmacionContrasena')?.value;
  return coincide ? null : { noCoincide: true };
}

/** RF-01: creación de una cuenta de usuario. */
@Component({
  selector: 'app-registro',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, MarcoComponent, VerContrasenaComponent],
  templateUrl: './registro.component.html',
  styleUrl: '../formulario-acceso.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class RegistroComponent {
  private readonly authService = inject(AuthService);
  private readonly notificacionService = inject(NotificacionService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly enviando = signal(false);
  readonly mensajeError = signal('');

  readonly formulario = inject(NonNullableFormBuilder).group(
    {
      nombre: ['', [validarTexto, Validators.maxLength(100)]],
      correo: ['', [validarTexto, validarCorreo, Validators.maxLength(120)]],
      contrasena: ['', [Validators.required, validarContrasena]],
      confirmacionContrasena: ['', Validators.required],
    },
    { validators: validarCoincidencia },
  );

  registrar(): void {
    this.mensajeError.set('');
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }
    const datos = this.formulario.getRawValue();
    this.enviando.set(true);
    this.authService
      .registrar({ ...datos, nombre: datos.nombre.trim(), correo: datos.correo.trim() })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ correo }) => {
          this.notificacionService.mostrarExito('Cuenta creada. Ya puede iniciar sesión');
          void this.router.navigateByUrl('/login', { state: { correo } });
        },
        error: (error: HttpErrorResponse) => {
          if (!marcarCamposConError(this.formulario, error)) {
            this.mensajeError.set(obtenerMensajeError(error));
          }
          this.enviando.set(false);
        },
      });
  }

  /** Devuelve el mensaje del campo, o un texto vacío si no tiene errores o aún no se ha usado. */
  obtenerMensaje(campo: Campo): string {
    const control = this.formulario.controls[campo];
    if (!control.touched) {
      return '';
    }
    if (control.errors) {
      const [regla, detalle] = Object.entries(control.errors)[0];
      return regla === 'servidor' ? String(detalle) : MENSAJES[campo][regla];
    }
    const noCoincide = campo === 'confirmacionContrasena' && this.formulario.hasError('noCoincide');
    return noCoincide ? 'Las contraseñas no coinciden' : '';
  }
}
