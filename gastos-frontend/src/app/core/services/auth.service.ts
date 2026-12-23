import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse, RegistroRequest, Sesion } from '../models/auth.model';
import { UsuarioResponse } from '../models/usuario.model';
import { leerToken } from '../utils/token.util';
import { NotificacionService } from './notificacion.service';

const CLAVE_SESION = 'gastos.sesion';

export const SESION_EXPIRADA = 'Su sesión expiró; inicie sesión nuevamente';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly notificacionService = inject(NotificacionService);
  private readonly url = `${environment.apiUrl}/auth`;

  private temporizador?: ReturnType<typeof setTimeout>;
  private readonly sesionActual = signal<Sesion | null>(null);
  readonly sesion = this.sesionActual.asReadonly();

  constructor() {
    this.recuperarSesion();
  }

  registrar(datos: RegistroRequest): Observable<UsuarioResponse> {
    return this.http.post<UsuarioResponse>(`${this.url}/registro`, datos);
  }

  iniciarSesion(credenciales: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.url}/login`, credenciales)
      .pipe(tap(({ token, nombre }) => this.abrirSesion(token, nombre)));
  }

  /** RF-03: elimina el token de este navegador y vuelve al inicio de sesión. */
  cerrarSesion(aviso?: string): void {
    this.limpiarSesion();
    if (aviso) {
      this.notificacionService.mostrarError(aviso);
    }
    void this.router.navigateByUrl('/login');
  }

  tieneSesionVigente(): boolean {
    const sesion = this.sesionActual();
    return sesion !== null && sesion.venceEn > Date.now();
  }

  /** El administrador no ve datos financieros, por eso no llega al panel (RF-02 y RF-05). */
  obtenerRutaInicial(): string {
    if (!this.tieneSesionVigente()) {
      return '/login';
    }
    return this.sesionActual()?.rol === 'ADMINISTRADOR' ? '/admin/usuarios' : '/panel';
  }

  private abrirSesion(token: string, nombre: string): void {
    const datos = leerToken(token);
    if (!datos || datos.venceEn <= Date.now()) {
      this.limpiarSesion();
      return;
    }
    localStorage.setItem(CLAVE_SESION, JSON.stringify({ token, nombre }));
    this.sesionActual.set({ token, nombre, ...datos });
    clearTimeout(this.temporizador);
    this.temporizador = setTimeout(() => this.cerrarSesion(SESION_EXPIRADA), datos.venceEn - Date.now());
  }

  private recuperarSesion(): void {
    try {
      const guardada = JSON.parse(localStorage.getItem(CLAVE_SESION) ?? 'null') as LoginResponse | null;
      if (guardada) {
        this.abrirSesion(guardada.token, guardada.nombre);
      }
    } catch {
      // Los datos guardados están dañados: se descartan y se pide iniciar sesión
      this.limpiarSesion();
    }
  }

  private limpiarSesion(): void {
    clearTimeout(this.temporizador);
    localStorage.removeItem(CLAVE_SESION);
    this.sesionActual.set(null);
  }
}
