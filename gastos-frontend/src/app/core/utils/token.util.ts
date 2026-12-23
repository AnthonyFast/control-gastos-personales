import { Rol } from '../models/auth.model';

export interface DatosToken {
  usuarioId: number;
  rol: Rol;
  /** Vencimiento en milisegundos, para compararlo con Date.now(). */
  venceEn: number;
}

/** Lee el contenido del token. No comprueba la firma: de eso se encarga el backend en cada petición. */
export function leerToken(token: string): DatosToken | null {
  try {
    const contenido = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const datos = JSON.parse(atob(contenido)) as { sub: string; rol: Rol; exp: number };
    const usuarioId = Number(datos.sub);
    if (!usuarioId || !datos.exp || !['USUARIO', 'ADMINISTRADOR'].includes(datos.rol)) {
      return null;
    }
    return { usuarioId, rol: datos.rol, venceEn: datos.exp * 1000 };
  } catch {
    // Un texto que no es un token se trata como si no hubiera sesión
    return null;
  }
}
