export interface CampoError {
  campo: string;
  mensaje: string;
}

/** Formato único de los errores de la API (sección 5.6 del documento de arquitectura). */
export interface ErrorResponse {
  fecha: string;
  estado: number;
  error: string;
  mensaje: string;
  campos: CampoError[];
}
