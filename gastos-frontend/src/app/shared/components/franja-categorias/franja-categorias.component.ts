import { ChangeDetectionStrategy, Component } from '@angular/core';

interface Banda {
  nombre: string;
  color: string;
  tamano: number;
}

/** Identidad visual del sistema: los colores de las categorías de gasto predeterminadas. Es decorativa. */
@Component({
  selector: 'app-franja-categorias',
  standalone: true,
  template: `
    @for (banda of bandas; track banda.nombre) {
      <div class="banda" [style.background-color]="banda.color" [style.flex-grow]="banda.tamano"></div>
    }
  `,
  styleUrl: './franja-categorias.component.scss',
  host: { 'aria-hidden': 'true' },
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class FranjaCategoriasComponent {
  // Mismos colores que database/02_datos_iniciales.sql
  readonly bandas: Banda[] = [
    { nombre: 'Alimentación', color: '#e65100', tamano: 8 },
    { nombre: 'Transporte', color: '#1565c0', tamano: 5 },
    { nombre: 'Vivienda', color: '#6a1b9a', tamano: 7 },
    { nombre: 'Servicios básicos', color: '#00838f', tamano: 4 },
    { nombre: 'Educación', color: '#283593', tamano: 3 },
    { nombre: 'Salud', color: '#c62828', tamano: 2 },
    { nombre: 'Entretenimiento', color: '#ad1457', tamano: 3 },
    { nombre: 'Otros gastos', color: '#546e7a', tamano: 1 },
  ];
}
