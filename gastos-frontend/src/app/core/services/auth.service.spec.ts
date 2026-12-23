import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { fakeAsync, TestBed, tick } from '@angular/core/testing';
import { Router } from '@angular/router';
import { crearToken } from '../../pruebas.util';
import { Rol } from '../models/auth.model';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let router: jasmine.SpyObj<Router>;

  beforeEach(() => {
    localStorage.clear();
    router = jasmine.createSpyObj<Router>('Router', ['navigateByUrl']);
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), { provide: Router, useValue: router }],
    });
  });

  afterEach(() => {
    TestBed.inject(AuthService).cerrarSesion();
    localStorage.clear();
  });

  function iniciarSesion(rol: Rol, minutos = 60): AuthService {
    const servicio = TestBed.inject(AuthService);
    servicio.iniciarSesion({ correo: 'maria@ejemplo.com', contrasena: 'Prueba123' }).subscribe();
    TestBed.inject(HttpTestingController)
      .expectOne({ method: 'POST', url: '/api/v1/auth/login' })
      .flush({ token: crearToken(rol, minutos), rol, nombre: 'María León' });
    return servicio;
  }

  it('RF-02: guarda la sesión y dirige al usuario a su panel', () => {
    const servicio = iniciarSesion('USUARIO');

    expect(servicio.sesion()).toEqual(jasmine.objectContaining({ nombre: 'María León', usuarioId: 7 }));
    expect(servicio.obtenerRutaInicial()).toBe('/panel');
  });

  it('RF-02: dirige al administrador a la gestión de usuarios', () => {
    expect(iniciarSesion('ADMINISTRADOR').obtenerRutaInicial()).toBe('/admin/usuarios');
  });

  it('RF-03: al cerrar sesión elimina el token y vuelve al login', () => {
    const servicio = iniciarSesion('USUARIO');

    servicio.cerrarSesion();

    expect(servicio.sesion()).toBeNull();
    expect(localStorage.length).toBe(0);
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
  });

  it('RF-03 y RNF-08: cierra la sesión sola cuando el token vence', fakeAsync(() => {
    const servicio = iniciarSesion('USUARIO', 60);

    tick(59 * 60_000);
    expect(servicio.sesion()).not.toBeNull();

    tick(60_000);
    expect(servicio.sesion()).toBeNull();
    expect(router.navigateByUrl).toHaveBeenCalledWith('/login');
    tick(10_000);
  }));

  it('RF-03: recupera la sesión al recargar la página', () => {
    localStorage.setItem('gastos.sesion', JSON.stringify({ token: crearToken('USUARIO', 5), nombre: 'María' }));

    expect(TestBed.inject(AuthService).tieneSesionVigente()).toBeTrue();
  });

  it('RF-03: descarta una sesión guardada que ya venció', () => {
    localStorage.setItem('gastos.sesion', JSON.stringify({ token: crearToken('USUARIO', -1), nombre: 'María' }));

    expect(TestBed.inject(AuthService).obtenerRutaInicial()).toBe('/login');
    expect(localStorage.length).toBe(0);
  });

  it('RF-03: descarta datos guardados que no se pueden leer', () => {
    localStorage.setItem('gastos.sesion', '{dañado');

    expect(TestBed.inject(AuthService).sesion()).toBeNull();
  });
});
