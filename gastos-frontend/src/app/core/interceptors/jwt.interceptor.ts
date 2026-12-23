import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

/** Agrega el token a las peticiones hacia la API, y solo a ellas. */
export const jwtInterceptor: HttpInterceptorFn = (peticion, siguiente) => {
  const sesion = inject(AuthService).sesion();
  if (!sesion || !peticion.url.startsWith(`${environment.apiUrl}/`)) {
    return siguiente(peticion);
  }
  return siguiente(peticion.clone({ setHeaders: { Authorization: `Bearer ${sesion.token}` } }));
};
