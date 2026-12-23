import { ChangeDetectionStrategy, Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Rol } from '../../core/models/auth.model';
import { AuthService } from '../../core/services/auth.service';
import { FranjaCategoriasComponent } from '../components/franja-categorias/franja-categorias.component';

interface OpcionMenu {
  ruta: string;
  texto: string;
  icono: string;
}

/** Cada módulo agrega aquí su opción cuando se termina. */
const OPCIONES: Record<Rol, OpcionMenu[]> = {
  USUARIO: [
    { ruta: '/panel', texto: 'Panel', icono: 'home' },
    { ruta: '/categorias', texto: 'Categorías', icono: 'category' },
  ],
  ADMINISTRADOR: [
    { ruta: '/admin/usuarios', texto: 'Usuarios', icono: 'group' },
    { ruta: '/admin/categorias', texto: 'Categorías', icono: 'category' },
  ],
};

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FranjaCategoriasComponent],
  templateUrl: './layout.component.html',
  styleUrl: './layout.component.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class LayoutComponent {
  private readonly authService = inject(AuthService);

  readonly nombre = computed(() => this.authService.sesion()?.nombre ?? '');
  readonly opciones = computed(() => {
    const rol = this.authService.sesion()?.rol;
    return rol ? OPCIONES[rol] : [];
  });

  cerrarSesion(): void {
    this.authService.cerrarSesion();
  }
}
