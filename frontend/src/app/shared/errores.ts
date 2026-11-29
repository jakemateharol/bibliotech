import { HttpErrorResponse } from '@angular/common/http';

/** Convierte un error HTTP del backend ({codigo, error}) en un mensaje para el usuario. */
export function mensajeDeError(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'No hay conexión con el servidor';
    }
    const cuerpo = err.error as { error?: string } | null;
    if (cuerpo && typeof cuerpo.error === 'string') {
      return cuerpo.error;
    }
    return `Error ${err.status}`;
  }
  return 'Error inesperado';
}
