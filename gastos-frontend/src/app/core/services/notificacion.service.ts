import { Injectable, signal } from '@angular/core';

export type TipoNotificacion = 'exito' | 'error';

export interface Notificacion {
  id: number;
  tipo: TipoNotificacion;
  mensaje: string;
}

const DURACION_MS = 6000;

/** Mensajes emergentes de confirmación y de error. */
@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private siguienteId = 1;
  private readonly lista = signal<Notificacion[]>([]);
  readonly notificaciones = this.lista.asReadonly();

  mostrarExito(mensaje: string): void {
    this.mostrar('exito', mensaje);
  }

  mostrarError(mensaje: string): void {
    this.mostrar('error', mensaje);
  }

  cerrar(id: number): void {
    this.lista.update((actuales) => actuales.filter((notificacion) => notificacion.id !== id));
  }

  private mostrar(tipo: TipoNotificacion, mensaje: string): void {
    const id = this.siguienteId++;
    // Si el mismo mensaje ya está en pantalla, se reemplaza en lugar de repetirlo
    this.lista.update((actuales) => [
      ...actuales.filter((notificacion) => notificacion.mensaje !== mensaje),
      { id, tipo, mensaje },
    ]);
    setTimeout(() => this.cerrar(id), DURACION_MS);
  }
}
