export type EstadoLibro = 'DISPONIBLE' | 'NO_DISPONIBLE';

export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado?: EstadoLibro;
}

export interface Estudiante {
  id?: number;
  dni: string;
  nombre: string;
  estado?: string;
}

export interface Prestamo {
  id: number;
  fechaPrestamo: string;
  estado: 'ACTIVO' | 'DEVUELTO';
  estudiante: Estudiante;
  libro: Libro;
}
