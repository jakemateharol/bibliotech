import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro.service';
import { Libro } from '../shared/modelos';

describe('LibroService (HttpTestingController)', () => {
  let service: LibroService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(LibroService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('listar() hace GET /api/libros y devuelve el catálogo', () => {
    const catalogo: Libro[] = [
      { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' },
    ];
    let recibido: Libro[] = [];

    service.listar().subscribe((libros) => (recibido = libros));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('GET');
    req.flush(catalogo);
    expect(recibido).toEqual(catalogo);
  });

  it('registrar() hace POST /api/libros con el libro en el cuerpo', () => {
    const nuevo: Libro = { isbn: '978-2', titulo: 'TDD', autor: 'Beck', ejemplaresDisponibles: 1 };
    let creado: Libro | undefined;

    service.registrar(nuevo).subscribe((l) => (creado = l));

    const req = http.expectOne('/api/libros');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(nuevo);
    req.flush({ ...nuevo, id: 9, estado: 'DISPONIBLE' }, { status: 201, statusText: 'Created' });
    expect(creado?.id).toBe(9);
  });

  it('registrar() propaga el 400 del backend', () => {
    let status = 0;

    service.registrar({ isbn: '', titulo: 'X', autor: 'Y', ejemplaresDisponibles: 1 }).subscribe({
      error: (e) => (status = e.status),
    });

    http.expectOne('/api/libros').flush({ codigo: 400, error: 'El ISBN es obligatorio' },
      { status: 400, statusText: 'Bad Request' });
    expect(status).toBe(400);
  });
});
