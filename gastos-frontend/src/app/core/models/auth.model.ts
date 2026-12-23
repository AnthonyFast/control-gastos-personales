export type Rol = 'USUARIO' | 'ADMINISTRADOR';

export interface RegistroRequest {
  nombre: string;
  correo: string;
  contrasena: string;
  confirmacionContrasena: string;
}

export interface LoginRequest {
  correo: string;
  contrasena: string;
}

export interface LoginResponse {
  token: string;
  rol: Rol;
  nombre: string;
}

/** Sesión abierta en este navegador. El id, el rol y el vencimiento se leen del token. */
export interface Sesion {
  token: string;
  nombre: string;
  usuarioId: number;
  rol: Rol;
  venceEn: number;
}
