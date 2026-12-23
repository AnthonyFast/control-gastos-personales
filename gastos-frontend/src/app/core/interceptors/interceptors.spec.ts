import { HttpClient, HttpContext, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AuthService } from '../services/auth.service';
import { NotificacionService } from '../services/notificacion.service';
import { errorInterceptor, SIN_AVISO } from './error.interceptor';
import { jwtInterceptor } from './jwt.interceptor';

describe('Interceptores', () => {
  let http: HttpClient;
  let servidor: HttpTestingController;
  let authService: jasmine.SpyObj<AuthService>;
  let notificacionService: jasmine.SpyObj<NotificacionService>;
  let recibioError: boolean;

  beforeEach(() => {
    recibioError = false;
    authService = jasmine.createSpyObj<AuthService>('AuthService', ['cerrarSesion', 'sesion']);
    authService.sesion.and.returnValue({
      token: 'abc', nombre: 'María', usuarioId: 7, rol: 'USUARIO', venceEn: Date.now() + 1000,
    });
    notificacionService = jasmine.createSpyObj<NotificacionService>('NotificacionService', ['mostrarError']);
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([jwtInterceptor, errorInterceptor])),
        provideHttpClientTesting(),
        { provide: AuthService, useValue: authService },
        { provide: NotificacionService, useValue: notificacionService },
      ],
    });
    http = TestBed.inject(HttpClient);
    servidor = TestBed.inject(HttpTestingController);
  });

  function responderError(url: string, estado: number, cuerpo: object | null): void {
    http.get(url).subscribe({ error: () => (recibioError = true) });
    servidor.expectOne(url).flush(cuerpo, { status: estado, statusText: 'Error' });
  }

  it('RF-04: agrega el token a las peticiones hacia la API', () => {
    http.get('/api/v1/categorias').subscribe();
    expect(servidor.expectOne('/api/v1/categorias').request.headers.get('Authorization')).toBe('Bearer abc');
  });

  it('RF-04: no envía el token a otras direcciones', () => {
    http.get('https://ejemplo.com/datos').subscribe();
    expect(servidor.expectOne('https://ejemplo.com/datos').request.headers.has('Authorization')).toBeFalse();
  });

  it('RF-03: un 401 cierra la sesión', () => {
    responderError('/api/v1/categorias', 401, { mensaje: 'Su sesión expiró; inicie sesión nuevamente' });
    expect(authService.cerrarSesion).toHaveBeenCalledTimes(1);
    expect(recibioError).toBeTrue();
  });

  it('RF-02: un 401 del login no cierra la sesión ni muestra un mensaje emergente', () => {
    responderError('/api/v1/auth/login', 401, { mensaje: 'Correo o contraseña incorrectos' });
    expect(authService.cerrarSesion).not.toHaveBeenCalled();
    expect(notificacionService.mostrarError).not.toHaveBeenCalled();
  });

  it('RNF-03: muestra el mensaje que envía el backend', () => {
    responderError('/api/v1/panel', 403, { mensaje: 'No tiene permiso para realizar esta acción' });
    expect(notificacionService.mostrarError).toHaveBeenCalledWith('No tiene permiso para realizar esta acción');
  });

  it('RNF-03: sin respuesta del backend muestra un mensaje sin códigos técnicos', () => {
    responderError('/api/v1/panel', 504, null);
    expect(notificacionService.mostrarError).toHaveBeenCalledWith(jasmine.stringContaining('No se pudo conectar'));
  });

  it('RNF-03: los errores por campo se dejan al formulario', () => {
    responderError('/api/v1/gastos', 400, { mensaje: 'Revise', campos: [{ campo: 'monto', mensaje: 'Mal' }] });
    expect(notificacionService.mostrarError).not.toHaveBeenCalled();
  });

  it('RF-08: una petición marcada con SIN_AVISO muestra ella misma su error', () => {
    const context = new HttpContext().set(SIN_AVISO, true);
    http.delete('/api/v1/categorias/13', { context }).subscribe({ error: () => (recibioError = true) });
    servidor.expectOne('/api/v1/categorias/13').flush({ mensaje: 'En uso' }, { status: 409, statusText: 'Error' });

    expect(notificacionService.mostrarError).not.toHaveBeenCalled();
    expect(recibioError).toBeTrue();
  });
});
