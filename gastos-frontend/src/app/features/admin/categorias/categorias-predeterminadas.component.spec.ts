import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { CategoriaResponse } from '../../../core/models/categoria.model';
import { CategoriaPredeterminadaService } from '../categoria-predeterminada.service';
import { CategoriasPredeterminadasComponent } from './categorias-predeterminadas.component';

describe('CategoriasPredeterminadasComponent', () => {
  const SALUD: CategoriaResponse = {
    id: 10, nombre: 'Salud', tipo: 'GASTO', color: '#C62828', icono: 'medical_services', predeterminada: true,
    activa: true,
  };
  let categoriaService: jasmine.SpyObj<CategoriaPredeterminadaService>;

  beforeEach(() => {
    categoriaService = jasmine.createSpyObj<CategoriaPredeterminadaService>(
      'CategoriaPredeterminadaService', ['listar', 'crear', 'editar', 'cambiarEstado'],
    );
    categoriaService.listar.and.returnValue(of([SALUD]));
    TestBed.configureTestingModule({
      imports: [CategoriasPredeterminadasComponent],
      providers: [{ provide: CategoriaPredeterminadaService, useValue: categoriaService }],
    });
  });

  function crear(): { pagina: HTMLElement; actualizar: () => void } {
    const fixture = TestBed.createComponent(CategoriasPredeterminadasComponent);
    fixture.detectChanges();
    return { pagina: fixture.nativeElement as HTMLElement, actualizar: () => fixture.detectChanges() };
  }

  it('RF-06: desactiva una categoría y no ofrece eliminarla', () => {
    categoriaService.cambiarEstado.and.returnValue(of({ ...SALUD, activa: false }));
    const { pagina, actualizar } = crear();

    pagina.querySelector<HTMLElement>('[aria-label="Desactivar Salud"]')?.click();
    actualizar();

    expect(categoriaService.cambiarEstado).toHaveBeenCalledOnceWith(10, false);
    const acciones = Array.from(pagina.querySelectorAll('li button')).map((boton) => boton.ariaLabel);
    expect(acciones).toEqual(['Editar Salud', 'Activar Salud']);
    expect(pagina.querySelector('.detalle')?.textContent).toContain('Gasto, desactivada');
  });

  it('RF-06: edita una categoría predeterminada', () => {
    categoriaService.editar.and.returnValue(of(SALUD));
    const { pagina, actualizar } = crear();

    pagina.querySelector<HTMLElement>('[aria-label="Editar Salud"]')?.click();
    actualizar();
    pagina.querySelector('app-categoria-form form')?.dispatchEvent(new Event('submit'));

    expect(categoriaService.editar).toHaveBeenCalledOnceWith(
      10, { nombre: 'Salud', tipo: 'GASTO', color: '#C62828', icono: 'medical_services' },
    );
  });

  it('RNF-03: si la lista no carga, ofrece reintentar', () => {
    categoriaService.listar.and.returnValue(throwError(() => new Error('sin conexión')));
    const { pagina, actualizar } = crear();
    expect(pagina.textContent).toContain('No se pudieron cargar las categorías');

    categoriaService.listar.and.returnValue(of([SALUD]));
    pagina.querySelector<HTMLElement>('.estado .boton')?.click();
    actualizar();
    expect(pagina.querySelectorAll('li').length).toBe(1);
  });
});
