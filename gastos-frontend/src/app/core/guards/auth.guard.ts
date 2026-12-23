import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** RF-04: sin una sesión vigente no se entra a las rutas privadas. */
export const authGuard: CanActivateFn = () =>
  inject(AuthService).tieneSesionVigente() || inject(Router).createUrlTree(['/login']);
