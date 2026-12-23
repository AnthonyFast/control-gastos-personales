import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CategoriaRequest, CategoriaResponse } from '../../core/models/categoria.model';
import { EstadoRequest } from '../../core/models/usuario.model';

@Injectable({ providedIn: 'root' })
export class CategoriaPredeterminadaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/admin/categorias`;

  listar(): Observable<CategoriaResponse[]> {
    return this.http.get<CategoriaResponse[]>(this.url);
  }

  crear(datos: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.post<CategoriaResponse>(this.url, datos);
  }

  editar(id: number, datos: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.put<CategoriaResponse>(`${this.url}/${id}`, datos);
  }

  cambiarEstado(id: number, activo: boolean): Observable<CategoriaResponse> {
    const datos: EstadoRequest = { activo };
    return this.http.patch<CategoriaResponse>(`${this.url}/${id}/estado`, datos);
  }
}
