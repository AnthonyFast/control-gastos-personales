import { HttpErrorResponse } from '@angular/common/http';
import { FormGroup } from '@angular/forms';
import { CampoError, ErrorResponse } from '../models/error.model';

const SIN_CONEXION = 'No se pudo conectar con el servidor. Revise su conexión e intente nuevamente';

/** Devuelve el mensaje que envió el backend o, si no llegó ninguno, uno sin códigos técnicos (RNF-03). */
export function obtenerMensajeError(error: HttpErrorResponse): string {
  return leerRespuesta(error)?.mensaje ?? SIN_CONEXION;
}

export function obtenerCamposError(error: HttpErrorResponse): CampoError[] {
  return leerRespuesta(error)?.campos ?? [];
}

/** Muestra cada error del backend junto a su campo. Devuelve false si ninguno corresponde al formulario. */
export function marcarCamposConError(formulario: FormGroup, error: HttpErrorResponse): boolean {
  let hayCampos = false;
  for (const { campo, mensaje } of obtenerCamposError(error)) {
    const control = formulario.get(campo);
    if (control) {
      control.setErrors({ servidor: mensaje });
      control.markAsTouched();
      hayCampos = true;
    }
  }
  return hayCampos;
}

function leerRespuesta(error: HttpErrorResponse): ErrorResponse | null {
  const cuerpo = error.error as Partial<ErrorResponse> | string | null;
  return cuerpo && typeof cuerpo === 'object' && cuerpo.mensaje ? (cuerpo as ErrorResponse) : null;
}
