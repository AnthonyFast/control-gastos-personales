import { HttpErrorResponse } from '@angular/common/http';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { CategoriaResponse } from '../../core/models/categoria.model';
import { CategoriaService } from './categoria.service';
import { CategoriasComponent } from './categorias.component';

describe('CategoriasComponent', () => {
  const COMUN = { color: '#00897B', icono: 'pets', activa: true };
  const ALIMENTACION: CategoriaResponse = {
    ...COMUN, id: 5, nombre: 'Alimentación', tipo: 'GASTO', predeterminada: true,
  };
  const GIMNASIO: CategoriaResponse = { ...COMUN, id: 13, nombre: 'Gimnasio', tipo: 'GASTO', predeterminada: false };
  const SUELDO: CategoriaResponse = { ...COMUN, id: 1, nombre: 'Sueldo', tipo: 'INGRESO', predeterminada: true };
  let categoriaService: jasmine.SpyObj<CategoriaService>;
  let fixture: ComponentFixture<CategoriasComponent>;
  let pagina: HTMLElement;

  beforeEach(() => {
    categoriaService = jasmine.createSpyObj<CategoriaService>(
      'CategoriaService', ['listar', 'crear', 'editar', 'eliminar'],
    );
    categoriaService.listar.and.returnValue(of([SUELDO, ALIMENTACION, GIMNASIO]));
    TestBed.configureTestingModule({
      imports: [CategoriasComponent],
      providers: [{ provide: CategoriaService, useValue: categoriaService }],
    });
    fixture = TestBed.createComponent(CategoriasComponent);
    pagina = fixture.nativeElement as HTMLElement;
    fixture.detectChanges();
  });

  function pulsar(selector: string): void {
    pagina.querySelector<HTMLElement>(selector)?.click();
    fixture.detectChanges();
  }

  function enviar(selector: string): void {
    pagina.querySelector(`${selector} form`)?.dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  function escribirNombre(nombre: string): void {
    const campo = pagina.querySelector('#categoria-nombre') as HTMLInputElement;
    campo.value = nombre;
    campo.dispatchEvent(new Event('input'));
  }

  function crearError(estado: number, mensaje: string, campo?: string): HttpErrorResponse {
    const campos = campo ? [{ campo, mensaje }] : [];
    return new HttpErrorResponse({ status: estado, error: { mensaje, campos } });
  }

  it('RF-09: separa las categorías por tipo', () => {
    const grupos = Array.from(pagina.querySelectorAll('section')).map((grupo) => [
      grupo.ariaLabel, grupo.querySelectorAll('li').length,
    ]);
    expect(grupos).toEqual([['Gastos', 2], ['Ingresos', 1]]);
  });

  it('RF-08: solo permite editar y eliminar las propias', () => {
    const acciones = Array.from(pagina.querySelectorAll('li button')).map((boton) => boton.ariaLabel);
    expect(acciones).toEqual(['Editar Gimnasio', 'Eliminar Gimnasio']);
  });

  it('RF-07: crea una categoría y vuelve a cargar la lista', () => {
    categoriaService.crear.and.returnValue(of(GIMNASIO));
    pulsar('.cabecera .boton');
    escribirNombre(' Mascotas ');
    enviar('app-categoria-form');

    expect(categoriaService.crear).toHaveBeenCalledOnceWith(
      { nombre: 'Mascotas', tipo: 'GASTO', color: '#2E7D32', icono: 'label' },
    );
    expect(pagina.querySelector<HTMLDialogElement>('app-categoria-form dialog')?.open).toBeFalse();
    expect(categoriaService.listar).toHaveBeenCalledTimes(2);
  });

  it('RF-07: el nombre es obligatorio y un nombre repetido se marca en su campo', () => {
    pulsar('.cabecera .boton');
    enviar('app-categoria-form');
    expect(pagina.querySelector('#categoria-nombre-error')?.textContent).toBe('Ingrese el nombre de la categoría');
    expect(categoriaService.crear).not.toHaveBeenCalled();

    const mensaje = 'Ya existe una categoría con ese nombre';
    categoriaService.crear.and.returnValue(throwError(() => crearError(409, mensaje, 'nombre')));
    escribirNombre('gimnasio');
    enviar('app-categoria-form');
    expect(pagina.querySelector('#categoria-nombre-error')?.textContent).toBe(mensaje);
  });

  it('RF-08: edita con los datos actuales y muestra si el tipo no se puede cambiar', () => {
    const mensaje = 'No puede cambiar el tipo';
    categoriaService.editar.and.returnValue(throwError(() => crearError(400, mensaje, 'tipo')));
    pulsar('[aria-label="Editar Gimnasio"]');
    enviar('app-categoria-form');

    expect(categoriaService.editar).toHaveBeenCalledOnceWith(
      13, { nombre: 'Gimnasio', tipo: 'GASTO', color: '#00897B', icono: 'pets' },
    );
    expect(pagina.querySelector('app-categoria-form [role=alert]')?.textContent).toBe(mensaje);
  });

  it('RF-08: elimina una categoría sin uso después de confirmar', () => {
    categoriaService.eliminar.and.returnValue(of(undefined));
    pulsar('[aria-label="Eliminar Gimnasio"]');
    expect(categoriaService.eliminar).not.toHaveBeenCalled();

    enviar('app-eliminar-categoria');
    expect(categoriaService.eliminar).toHaveBeenCalledOnceWith(13, undefined);
    expect(categoriaService.listar).toHaveBeenCalledTimes(2);
  });

  it('RF-08: si está en uso pide un reemplazo del mismo tipo', () => {
    categoriaService.eliminar.and.returnValue(throwError(() => crearError(409, 'Está en uso')));
    pulsar('[aria-label="Eliminar Gimnasio"]');
    enviar('app-eliminar-categoria');

    const lista = pagina.querySelector('#reemplazo') as HTMLSelectElement;
    expect(Array.from(lista.options).map(({ text }) => text)).toEqual(['Elija una categoría', 'Alimentación']);

    enviar('app-eliminar-categoria');
    expect(pagina.querySelector('#reemplazo-error')?.textContent).toBe('Elija la categoría de reemplazo');

    categoriaService.eliminar.and.returnValue(of(undefined));
    lista.value = lista.options[1].value;
    lista.dispatchEvent(new Event('change'));
    enviar('app-eliminar-categoria');
    expect(categoriaService.eliminar).toHaveBeenCalledWith(13, 5);
  });
});
