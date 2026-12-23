import { Rol } from './auth.model';

export interface UsuarioResponse {
  id: number;
  nombre: string;
  correo: string;
  rol: Rol;
  activo: boolean;
  fechaRegistro: string;
}

export interface EstadoRequest {
  activo: boolean;
}
