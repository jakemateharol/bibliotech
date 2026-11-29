import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { LibroService } from '../libros/libro.service';
import { mensajeDeError } from '../shared/errores';
import { Estudiante, Libro, Prestamo } from '../shared/modelos';
import { EstudianteService } from './estudiante.service';
import { PrestamoService } from './prestamo.service';

@Component({
  selector: 'app-prestamos',
  imports: [ReactiveFormsModule],
  templateUrl: './prestamos.component.html',
  styleUrl: './prestamos.component.css',
})
export class PrestamosComponent implements OnInit {
  private readonly prestamoService = inject(PrestamoService);
  private readonly estudianteService = inject(EstudianteService);
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  readonly libros = signal<Libro[]>([]);
  readonly estudiantes = signal<Estudiante[]>([]);
  readonly prestamos = signal<Prestamo[]>([]);
  readonly exito = signal('');
  readonly error = signal('');

  readonly formEstudiante = this.fb.nonNullable.group({
    dni: ['', [Validators.required, Validators.pattern(/\S/)]],
    nombre: ['', [Validators.required, Validators.pattern(/\S/)]],
  });

  readonly formPrestamo = this.fb.group({
    estudianteId: [null as number | null, Validators.required],
    libroId: [null as number | null, Validators.required],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    forkJoin({
      libros: this.libroService.listar(),
      estudiantes: this.estudianteService.listar(),
      prestamos: this.prestamoService.listar(),
    }).subscribe({
      next: ({ libros, estudiantes, prestamos }) => {
        this.libros.set(libros);
        this.estudiantes.set(estudiantes);
        this.prestamos.set(prestamos);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  registrarEstudiante(): void {
    this.limpiarMensajes();
    if (this.formEstudiante.invalid) {
      this.formEstudiante.markAllAsTouched();
      this.error.set('El DNI y el nombre son obligatorios');
      return;
    }
    this.estudianteService.registrar(this.formEstudiante.getRawValue()).subscribe({
      next: (est) => {
        this.exito.set(`Estudiante ${est.nombre} registrado (${est.estado})`);
        this.formEstudiante.reset();
        this.formPrestamo.patchValue({ estudianteId: est.id ?? null });
        this.cargar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  prestar(): void {
    this.limpiarMensajes();
    const { estudianteId, libroId } = this.formPrestamo.getRawValue();
    if (estudianteId == null || libroId == null) {
      this.error.set('Seleccione un estudiante y un libro');
      return;
    }
    this.prestamoService.registrar(Number(estudianteId), Number(libroId)).subscribe({
      next: (p) => {
        this.exito.set(`Préstamo #${p.id} registrado. Quedan ${p.libro.ejemplaresDisponibles} ejemplares de "${p.libro.titulo}"`);
        this.cargar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  devolver(prestamo: Prestamo): void {
    this.limpiarMensajes();
    this.prestamoService.devolver(prestamo.id).subscribe({
      next: (p) => {
        this.exito.set(`Préstamo #${p.id} devuelto. "${p.libro.titulo}" tiene ${p.libro.ejemplaresDisponibles} ejemplares`);
        this.cargar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  private limpiarMensajes(): void {
    this.exito.set('');
    this.error.set('');
  }
}
