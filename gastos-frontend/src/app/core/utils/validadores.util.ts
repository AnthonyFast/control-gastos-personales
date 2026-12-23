import { AbstractControl, ValidationErrors, Validators } from '@angular/forms';

/** Mismas reglas que RegistroRequest en el backend, que es el que decide (SE-05). */
export const validarCorreo = Validators.pattern(/^\s*[^@\s]+@[^@\s]+\.[^@\s]+\s*$/);
export const validarContrasena = Validators.pattern(/^(?=.*\p{L})(?=.*\d).{8,}$/u);

/** Rechaza los textos vacíos o formados solo por espacios. */
export function validarTexto(control: AbstractControl<string>): ValidationErrors | null {
  return control.value.trim() ? null : { required: true };
}
