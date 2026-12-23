import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { AuthService } from '../../../core/services/auth.service';
import { RegistroComponent } from './registro.component';

describe('RegistroComponent', () => {
  const DATOS = {
    nombre: 'María León',
    correo: 'maria@ejemplo.com',
    contrasena: 'Prueba123',
    confirmacionContrasena: 'Prueba123',
  };
  let fixture: ComponentFixture<RegistroComponent>;
  let authService: jasmine.SpyObj<AuthService>;

  beforeEach(() => {
    authService = jasmine.createSpyObj<AuthService>('AuthService', ['registrar']);
    TestBed.configureTestingModule({
      imports: [RegistroComponent],
      providers: [provideRouter([]), { provide: AuthService, useValue: authService }],
    });
    fixture = TestBed.createComponent(RegistroComponent);
    fixture.detectChanges();
  });

  function enviar(cambios: Partial<typeof DATOS> = {}): void {
    fixture.componentInstance.formulario.setValue({ ...DATOS, ...cambios });
    fixture.componentInstance.registrar();
    fixture.detectChanges();
  }

  for (const contrasena of ['abcdef1', 'abcdefgh', '12345678']) {
    it(`RF-01: rechaza la contraseña «${contrasena}»`, () => {
      enviar({ contrasena, confirmacionContrasena: contrasena });

      expect(fixture.componentInstance.obtenerMensaje('contrasena')).toContain('Use al menos 8 caracteres');
      expect(authService.registrar).not.toHaveBeenCalled();
    });
  }

  it('RF-01: rechaza un correo sin formato válido', () => {
    enviar({ correo: 'maria@ejemplo' });
    expect(fixture.componentInstance.obtenerMensaje('correo')).toContain('Ingrese un correo válido');
  });

  it('RF-01: la confirmación debe coincidir', () => {
    enviar({ confirmacionContrasena: 'Prueba124' });
    expect(fixture.componentInstance.obtenerMensaje('confirmacionContrasena')).toBe('Las contraseñas no coinciden');
    expect(authService.registrar).not.toHaveBeenCalled();
  });

  it('RF-01: con datos válidos crea la cuenta y pasa al login con el correo escrito', () => {
    const navegar = spyOn(TestBed.inject(Router), 'navigateByUrl').and.resolveTo(true);
    authService.registrar.and.returnValue(
      of({ id: 1, nombre: DATOS.nombre, correo: DATOS.correo, rol: 'USUARIO', activo: true, fechaRegistro: '' }),
    );

    enviar({ nombre: ' María León ' });

    expect(authService.registrar).toHaveBeenCalledWith(DATOS);
    expect(navegar).toHaveBeenCalledWith('/login', { state: { correo: DATOS.correo } });
  });

  it('RF-01: un correo repetido se marca junto a su campo', () => {
    const mensaje = 'Ya existe una cuenta con ese correo';
    const error = new HttpErrorResponse({ status: 409, error: { mensaje, campos: [{ campo: 'correo', mensaje }] } });
    authService.registrar.and.returnValue(throwError(() => error));

    enviar();

    const pagina = fixture.nativeElement as HTMLElement;
    expect(pagina.querySelector('#correo-error')?.textContent).toBe(mensaje);
    expect(pagina.querySelector('[role=alert]')).toBeNull();
  });
});
