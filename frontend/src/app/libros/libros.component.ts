import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Libro } from '../shared/modelos';
import { mensajeDeError } from '../shared/errores';
import { LibroService } from './libro.service';

@Component({
  selector: 'app-libros',
  imports: [ReactiveFormsModule],
  templateUrl: './libros.component.html',
  styleUrl: './libros.component.css',
})
export class LibrosComponent implements OnInit {
  private readonly libroService = inject(LibroService);
  private readonly fb = inject(FormBuilder);

  readonly libros = signal<Libro[]>([]);
  readonly exito = signal('');
  readonly error = signal('');
  readonly enviado = signal(false);

  readonly form = this.fb.nonNullable.group({
    isbn: ['', [Validators.required, Validators.pattern(/\S/)]],
    titulo: ['', [Validators.required, Validators.pattern(/\S/)]],
    autor: ['', [Validators.required, Validators.pattern(/\S/)]],
    ejemplaresDisponibles: [0, [Validators.required, Validators.min(0)]],
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (libros) => this.libros.set(libros),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  mostrarError(campo: 'isbn' | 'titulo' | 'autor' | 'ejemplaresDisponibles'): boolean {
    const control = this.form.controls[campo];
    return control.invalid && (control.touched || this.enviado());
  }

  registrar(): void {
    this.enviado.set(true);
    this.exito.set('');
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.libroService.registrar(this.form.getRawValue()).subscribe({
      next: (libro) => {
        this.exito.set(`Libro "${libro.titulo}" registrado`);
        this.form.reset();
        this.enviado.set(false);
        this.cargar();
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
