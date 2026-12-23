import { HttpClient, HttpContext } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { SIN_AVISO } from '../../core/interceptors/error.interceptor';
import { CategoriaRequest, CategoriaResponse } from '../../core/models/categoria.model';

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/categorias`;

  listar(): Observable<CategoriaResponse[]> {
    return this.http.get<CategoriaResponse[]>(this.url);
  }

  crear(datos: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.post<CategoriaResponse>(this.url, datos);
  }

  editar(id: number, datos: CategoriaRequest): Observable<CategoriaResponse> {
    return this.http.put<CategoriaResponse>(`${this.url}/${id}`, datos);
  }

  /** Los errores no se avisan aparte: el diálogo de eliminación los muestra y, si hace falta, pide un reemplazo. */
  eliminar(id: number, reemplazoId?: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`, {
      params: reemplazoId ? { reemplazoId } : {},
      context: new HttpContext().set(SIN_AVISO, true),
    });
  }
}
