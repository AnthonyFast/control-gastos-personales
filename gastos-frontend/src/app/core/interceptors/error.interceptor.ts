import { HttpContextToken, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService, SESION_EXPIRADA } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';
import { obtenerCamposError, obtenerMensajeError } from '../utils/error.util';

/** Una petición con esta marca muestra ella misma sus errores, salvo el de sesión vencida. */
export const SIN_AVISO = new HttpContextToken<boolean>(() => false);

/** Trata los errores comunes de la API. Los pasa también al componente, para que termine su carga. */
export const errorInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  // El login y el registro muestran sus errores en el formulario: allí un 401 no es una sesión vencida
  if (peticion.url.startsWith(`${environment.apiUrl}/auth/`)) {
    return siguiente(peticion);
  }
  const authService = inject(AuthService);
  const notificacionService = inject(NotificacionService);

  return siguiente(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        authService.cerrarSesion(SESION_EXPIRADA);
      } else if (!peticion.context.get(SIN_AVISO) && obtenerCamposError(error).length === 0) {
        notificacionService.mostrarError(obtenerMensajeError(error));
      }
      return throwError(() => error);
    }),
  );
};
