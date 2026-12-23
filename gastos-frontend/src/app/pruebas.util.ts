import { Rol } from './core/models/auth.model';

/** Arma un token de prueba con la misma forma que los del backend. La firma no es real. */
export function crearToken(rol: Rol, minutos: number, usuarioId = 7): string {
  const contenido = { sub: String(usuarioId), rol, exp: Math.floor(Date.now() / 1000) + minutos * 60 };
  return `cabecera.${btoa(JSON.stringify(contenido))}.firma`;
}
