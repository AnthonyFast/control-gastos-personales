import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { LoginComponent } from './login.component';

describe('LoginComponent', () => {
  let fixture: ComponentFixture<LoginComponent>;
  let pagina: HTMLElement;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    authService = jasmine.createSpyObj<AuthService>('AuthService', ['iniciarSesion', 'obtenerRutaInicial']);
    TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: authService }],
    });
    fixture = TestBed.createComponent(LoginComponent);
    pagina = fixture.nativeElement as HTMLElement;
    fixture.detectChanges();
  });

  function enviar(correo: string, contrasena: string): void {
    fixture.componentInstance.formulario.setValue({ correo, contrasena });
    pagina.querySelector('form')?.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  it('RNF-03: con campos vacíos muestra los mensajes y no llama al backend', () => {
    enviar(' ', '');

    const mensajes = Array.from(pagina.querySelectorAll('.campo-error')).map((error) => error.textContent);
    expect(mensajes).toEqual(['Ingrese su correo electrónico', 'Ingrese su contraseña']);
    expect(authService.iniciarSesion).not.toHaveBeenCalled();
  });

  it('RF-02: con credenciales correctas va a la pantalla inicial del rol', () => {
    const navegar = spyOn(TestBed.inject(Router), 'navigateByUrl').and.resolveTo(true);
    authService.iniciarSesion.and.returnValue(of({ token: 'abc', rol: 'USUARIO', nombre: 'María' }));
    authService.obtenerRutaInicial.and.returnValue('/panel');

    enviar(' maria@ejemplo.com ', 'Prueba123');

    expect(authService.iniciarSesion).toHaveBeenCalledWith({ correo: 'maria@ejemplo.com', contrasena: 'Prueba123' });
    expect(navegar).toHaveBeenCalledWith('/panel');
  });

  it('RF-02: con credenciales incorrectas muestra el mensaje y borra solo la contraseña', () => {
    const error = new HttpErrorResponse({ status: 401, error: { mensaje: 'Correo o contraseña incorrectos' } });
    authService.iniciarSesion.and.returnValue(throwError(() => error));

    enviar('maria@ejemplo.com', 'Prueba124');

    expect(pagina.querySelector('[role=alert]')?.textContent).toBe('Correo o contraseña incorrectos');
    expect(fixture.componentInstance.formulario.getRawValue()).toEqual({ correo: 'maria@ejemplo.com', contrasena: '' });
    expect(pagina.querySelector<HTMLButtonElement>('button[type=submit]')?.disabled).toBeFalse();
  });

  it('RF-02: el ojo muestra y vuelve a ocultar la contraseña', () => {
    const campo = pagina.querySelector<HTMLInputElement>('#contrasena');
    const ojo = pagina.querySelector<HTMLButtonElement>('app-ver-contrasena button');

    ojo?.click();
    fixture.detectChanges();
    expect(campo?.type).toBe('text');
    expect(ojo?.title).toBe('Ocultar contraseña');

    ojo?.click();
    expect(campo?.type).toBe('password');
    expect(authService.iniciarSesion).not.toHaveBeenCalled();
  });
});
