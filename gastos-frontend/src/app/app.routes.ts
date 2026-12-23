import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';
import { AuthService } from './core/services/auth.service';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: () => inject(AuthService).obtenerRutaInicial() },
  {
    path: 'login',
    title: 'Iniciar sesión | Control de gastos',
    loadComponent: () => import('./features/auth/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'registro',
    title: 'Crear cuenta | Control de gastos',
    loadComponent: () => import('./features/auth/registro/registro.component').then((m) => m.RegistroComponent),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./shared/layout/layout.component').then((m) => m.LayoutComponent),
    children: [
      {
        path: 'panel',
        title: 'Panel principal | Control de gastos',
        canActivate: [roleGuard],
        data: { rol: 'USUARIO' },
        loadComponent: () => import('./features/panel/panel.component').then((m) => m.PanelComponent),
      },
      {
        path: 'categorias',
        title: 'Categorías | Control de gastos',
        canActivate: [roleGuard],
        data: { rol: 'USUARIO' },
        loadComponent: () => import('./features/categorias/categorias.component').then((m) => m.CategoriasComponent),
      },
      {
        path: 'admin/usuarios',
        title: 'Usuarios | Control de gastos',
        canActivate: [roleGuard],
        data: { rol: 'ADMINISTRADOR' },
        loadComponent: () => import('./features/admin/usuarios/usuarios.component').then((m) => m.UsuariosComponent),
      },
      {
        path: 'admin/categorias',
        title: 'Categorías predeterminadas | Control de gastos',
        canActivate: [roleGuard],
        data: { rol: 'ADMINISTRADOR' },
        loadComponent: () =>
          import('./features/admin/categorias/categorias-predeterminadas.component').then(
            (m) => m.CategoriasPredeterminadasComponent,
          ),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
