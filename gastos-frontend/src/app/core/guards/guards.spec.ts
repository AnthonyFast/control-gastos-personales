import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, provideRouter, RouterStateSnapshot, UrlTree } from '@angular/router';
import { Rol } from '../models/auth.model';
import { AuthService } from '../services/auth.service';
import { authGuard } from './auth.guard';
import { roleGuard } from './role.guard';

describe('Guards', () => {
  const estado = {} as RouterStateSnapshot;

  function preparar(rol: Rol | null): void {
    const rutaInicial = rol === 'ADMINISTRADOR' ? '/admin/usuarios' : '/panel';
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: {
            sesion: () => (rol ? { rol } : null),
            tieneSesionVigente: () => rol !== null,
            obtenerRutaInicial: () => rutaInicial,
          },
        },
      ],
    });
  }

  function entrar(rolRequerido: Rol): boolean | UrlTree {
    const ruta = { data: { rol: rolRequerido } } as unknown as ActivatedRouteSnapshot;
    return TestBed.runInInjectionContext(() => roleGuard(ruta, estado)) as boolean | UrlTree;
  }

  it('RF-04: authGuard envía al login a quien no tiene sesión', () => {
    preparar(null);
    const resultado = TestBed.runInInjectionContext(() => authGuard({} as ActivatedRouteSnapshot, estado));
    expect(String(resultado)).toBe('/login');
  });

  it('RF-04: authGuard deja pasar a quien tiene sesión', () => {
    preparar('USUARIO');
    expect(TestBed.runInInjectionContext(() => authGuard({} as ActivatedRouteSnapshot, estado))).toBeTrue();
  });

  it('RF-04: roleGuard deja entrar a cada rol a sus pantallas', () => {
    preparar('USUARIO');
    expect(entrar('USUARIO')).toBeTrue();
  });

  it('RF-04: un usuario no entra a la administración', () => {
    preparar('USUARIO');
    expect(String(entrar('ADMINISTRADOR'))).toBe('/panel');
  });

  it('RF-05: el administrador no entra a las pantallas financieras', () => {
    preparar('ADMINISTRADOR');
    expect(String(entrar('USUARIO'))).toBe('/admin/usuarios');
  });
});
