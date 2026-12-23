import { ComponentFixture, fakeAsync, TestBed, tick } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { UsuarioResponse } from '../../../core/models/usuario.model';
import { AuthService } from '../../../core/services/auth.service';
import { UsuarioService } from '../usuario.service';
import { UsuariosComponent } from './usuarios.component';

describe('UsuariosComponent', () => {
  const ADMINISTRADOR: UsuarioResponse = {
    id: 1, nombre: 'Administrador', correo: 'admin@gastos.com', rol: 'ADMINISTRADOR', activo: true,
    fechaRegistro: '2026-09-01T08:00:00',
  };
  const MARIA: UsuarioResponse = {
    id: 2, nombre: 'María León', correo: 'maria@ejemplo.com', rol: 'USUARIO', activo: true,
    fechaRegistro: '2026-09-15T10:20:00',
  };
  let usuarioService: jasmine.SpyObj<UsuarioService>;
  let fixture: ComponentFixture<UsuariosComponent>;
  let pagina: HTMLElement;

  beforeEach(() => {
    usuarioService = jasmine.createSpyObj<UsuarioService>('UsuarioService', ['listar', 'cambiarEstado']);
    usuarioService.listar.and.returnValue(of([ADMINISTRADOR, MARIA]));
    TestBed.configureTestingModule({
      imports: [UsuariosComponent],
      providers: [
        { provide: UsuarioService, useValue: usuarioService },
        { provide: AuthService, useValue: { sesion: () => ({ usuarioId: 1 }) } },
      ],
    });
  });

  function crear(): void {
    fixture = TestBed.createComponent(UsuariosComponent);
    pagina = fixture.nativeElement as HTMLElement;
    fixture.detectChanges();
  }

  it('RF-05: lista a los usuarios y no permite desactivar la cuenta propia', () => {
    crear();

    const botones = Array.from(pagina.querySelectorAll('tbody button')).map((boton) => boton.ariaLabel);
    expect(pagina.querySelectorAll('tbody tr').length).toBe(2);
    expect(botones).toEqual(['Desactivar a María León']);
  });

  it('RF-05: busca con el texto escrito', fakeAsync(() => {
    crear();

    fixture.componentInstance.buscar.setValue(' leon ');
    tick(300);

    expect(usuarioService.listar.calls.allArgs()).toEqual([[''], ['leon']]);
  }));

  it('RF-05: desactiva solo después de confirmar', () => {
    usuarioService.cambiarEstado.and.returnValue(of({ ...MARIA, activo: false }));
    crear();

    pagina.querySelector<HTMLButtonElement>('tbody button')?.click();
    fixture.detectChanges();
    expect(pagina.querySelector('dialog')?.open).toBeTrue();
    expect(usuarioService.cambiarEstado).not.toHaveBeenCalled();

    pagina.querySelector<HTMLButtonElement>('dialog .boton:not(.boton-secundario)')?.click();
    fixture.detectChanges();
    expect(usuarioService.cambiarEstado).toHaveBeenCalledOnceWith(2, false);
    expect(pagina.querySelector('.inactivo')?.textContent?.trim()).toBe('Inactivo');
  });

  it('RNF-03: si la lista no carga, ofrece reintentar', () => {
    usuarioService.listar.and.returnValue(throwError(() => new Error('sin conexión')));
    crear();
    expect(pagina.textContent).toContain('No se pudo cargar la lista de usuarios');

    usuarioService.listar.and.returnValue(of([MARIA]));
    pagina.querySelector<HTMLButtonElement>('.estado button')?.click();
    fixture.detectChanges();
    expect(pagina.querySelectorAll('tbody tr').length).toBe(1);
  });
});
