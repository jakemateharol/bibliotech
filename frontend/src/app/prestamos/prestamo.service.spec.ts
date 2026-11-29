import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamoService } from './prestamo.service';
import { EstudianteService } from './estudiante.service';

describe('PrestamoService y EstudianteService (HttpTestingController)', () => {
  let prestamos: PrestamoService;
  let estudiantes: EstudianteService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    prestamos = TestBed.inject(PrestamoService);
    estudiantes = TestBed.inject(EstudianteService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('registrar() hace POST /api/prestamos con {estudianteId, libroId}', () => {
    prestamos.registrar(1, 2).subscribe();

    const req = http.expectOne('/api/prestamos');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ estudianteId: 1, libroId: 2 });
    req.flush({});
  });

  it('devolver() hace PUT /api/prestamos/{id}/devolucion', () => {
    prestamos.devolver(7).subscribe();

    const req = http.expectOne('/api/prestamos/7/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({});
  });

  it('listar() hace GET /api/prestamos', () => {
    let total = -1;
    prestamos.listar().subscribe((lista) => (total = lista.length));

    http.expectOne('/api/prestamos').flush([]);
    expect(total).toBe(0);
  });

  it('EstudianteService lista (GET) y registra (POST)', () => {
    estudiantes.listar().subscribe();
    estudiantes.registrar({ dni: '7001', nombre: 'Luis' }).subscribe();

    expect(http.expectOne((r) => r.method === 'GET' && r.url === '/api/estudiantes')).toBeTruthy();
    const post = http.expectOne((r) => r.method === 'POST' && r.url === '/api/estudiantes');
    expect(post.request.body).toEqual({ dni: '7001', nombre: 'Luis' });
  });
});
