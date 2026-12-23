import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** RF-04: cada rol entra solo a sus pantallas. La ruta indica el rol en data.rol. */
export const roleGuard: CanActivateFn = (ruta) => {
  const authService = inject(AuthService);
  if (authService.sesion()?.rol === ruta.data['rol']) {
    return true;
  }
  return inject(Router).parseUrl(authService.obtenerRutaInicial());
};
