import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibrosComponent } from './libros.component';
import { Libro } from '../shared/modelos';

describe('LibrosComponent (/libros)', () => {
  let fixture: ComponentFixture<LibrosComponent>;
  let component: LibrosComponent;
  let http: HttpTestingController;

  const catalogo: Libro[] = [
    { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' },
    { id: 2, isbn: '978-2', titulo: 'SQL', autor: 'Codd', ejemplaresDisponibles: 0, estado: 'NO_DISPONIBLE' },
  ];

  const html = () => fixture.nativeElement as HTMLElement;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LibrosComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(LibrosComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    http.expectOne('/api/libros').flush(catalogo);
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('muestra los libros con su estado', () => {
    const filas = html().querySelectorAll('tbody tr');
    expect(filas.length).toBe(2);
    expect(filas[1].textContent).toContain('NO_DISPONIBLE');
  });

  it('sin ISBN muestra "El ISBN es obligatorio" y no llama al backend', async () => {
    component.form.setValue({ isbn: '', titulo: 'Nuevo', autor: 'Autor', ejemplaresDisponibles: 1 });

    component.registrar();
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="error-isbn"]')?.textContent).toContain('El ISBN es obligatorio');
    http.expectNone('/api/libros');
  });

  it('con ejemplares negativos muestra el error del campo', async () => {
    component.form.setValue({ isbn: '978-3', titulo: 'Nuevo', autor: 'Autor', ejemplaresDisponibles: -1 });

    component.registrar();
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="error-ejemplares"]')).not.toBeNull();
  });

  it('con título y autor vacíos muestra ambos errores', async () => {
    component.form.setValue({ isbn: '978-3', titulo: '  ', autor: '', ejemplaresDisponibles: 1 });

    component.registrar();
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="error-titulo"]')).not.toBeNull();
    expect(html().querySelector('[data-cy="error-autor"]')).not.toBeNull();
  });

  it('un libro válido se envía por POST y recarga la lista', async () => {
    component.form.setValue({ isbn: '978-3', titulo: 'TDD', autor: 'Beck', ejemplaresDisponibles: 0 });

    component.registrar();
    const post = http.expectOne((r) => r.method === 'POST' && r.url === '/api/libros');
    expect(post.request.body.ejemplaresDisponibles).toBe(0);
    post.flush({ id: 3, isbn: '978-3', titulo: 'TDD', autor: 'Beck', ejemplaresDisponibles: 0, estado: 'NO_DISPONIBLE' });
    http.expectOne((r) => r.method === 'GET').flush(catalogo);
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="mensaje-exito"]')?.textContent).toContain('TDD');
  });

  it('muestra el mensaje del backend si el ISBN está repetido (409)', async () => {
    component.form.setValue({ isbn: '978-1', titulo: 'Otro', autor: 'X', ejemplaresDisponibles: 1 });

    component.registrar();
    http.expectOne('/api/libros').flush({ codigo: 409, error: 'El ISBN 978-1 ya está registrado' },
      { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="mensaje-error"]')?.textContent).toContain('ya está registrado');
  });
});
