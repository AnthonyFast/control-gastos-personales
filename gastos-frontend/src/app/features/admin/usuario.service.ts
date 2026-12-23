import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { EstadoRequest, UsuarioResponse } from '../../core/models/usuario.model';

@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/admin/usuarios`;

  listar(buscar: string): Observable<UsuarioResponse[]> {
    return this.http.get<UsuarioResponse[]>(this.url, { params: { buscar } });
  }

  cambiarEstado(id: number, activo: boolean): Observable<UsuarioResponse> {
    const datos: EstadoRequest = { activo };
    return this.http.patch<UsuarioResponse>(`${this.url}/${id}/estado`, datos);
  }
}
