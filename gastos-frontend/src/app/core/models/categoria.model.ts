export type TipoCategoria = 'INGRESO' | 'GASTO';

export interface CategoriaRequest {
  nombre: string;
  tipo: TipoCategoria;
  color: string;
  icono: string;
}

export interface CategoriaResponse {
  id: number;
  nombre: string;
  tipo: TipoCategoria;
  color: string;
  icono: string;
  predeterminada: boolean;
  activa: boolean;
}
