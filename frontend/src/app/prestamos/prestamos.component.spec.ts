import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamosComponent } from './prestamos.component';
import { Estudiante, Libro, Prestamo } from '../shared/modelos';

describe('PrestamosComponent (/prestamos)', () => {
  let fixture: ComponentFixture<PrestamosComponent>;
  let component: PrestamosComponent;
  let http: HttpTestingController;

  const libro: Libro = { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 2, estado: 'DISPONIBLE' };
  const estudiante: Estudiante = { id: 1, dni: '4001', nombre: 'Ana', estado: 'ACTIVO' };
  const prestamoActivo: Prestamo = { id: 5, fechaPrestamo: '2026-11-28', estado: 'ACTIVO', estudiante, libro };

  const html = () => fixture.nativeElement as HTMLElement;

  function responderCarga(prestamos: Prestamo[] = [prestamoActivo]): void {
    http.expectOne('/api/libros').flush([libro]);
    http.expectOne((r) => r.method === 'GET' && r.url === '/api/estudiantes').flush([estudiante]);
    http.expectOne((r) => r.method === 'GET' && r.url === '/api/prestamos').flush(prestamos);
  }

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PrestamosComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(PrestamosComponent);
    component = fixture.componentInstance;
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
    responderCarga();
    await fixture.whenStable();
  });

  afterEach(() => http.verify());

  it('carga estudiantes, libros y préstamos, con botón Devolver para los ACTIVOS', () => {
    expect(component.libros().length).toBe(1);
    expect(html().querySelectorAll('[data-cy="btn-devolver"]').length).toBe(1);
  });

  it('RN-03: registra el préstamo y muestra los ejemplares que quedan', async () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 1 });

    component.prestar();
    const post = http.expectOne((r) => r.method === 'POST' && r.url === '/api/prestamos');
    expect(post.request.body).toEqual({ estudianteId: 1, libroId: 1 });
    post.flush({ ...prestamoActivo, id: 6, libro: { ...libro, ejemplaresDisponibles: 1 } });
    responderCarga();
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="mensaje-exito"]')?.textContent).toContain('Quedan 1 ejemplares');
  });

  it('RN-03: muestra el rechazo del backend (409 sin ejemplares)', async () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 1 });

    component.prestar();
    http.expectOne((r) => r.method === 'POST').flush(
      { codigo: 409, error: 'El libro no tiene ejemplares disponibles' },
      { status: 409, statusText: 'Conflict' });
    await fixture.whenStable();

    expect(html().querySelector('[data-cy="mensaje-error"]')?.textContent).toContain('no tiene ejemplares');
  });

  it('sin estudiante o libro seleccionado no llama al backend', async () => {
    component.prestar();
    await fixture.whenStable();

    expect(component.error()).toBe('Seleccione un estudiante y un libro');
    http.expectNone('/api/prestamos');
  });

  it('RN-04: devolver hace PUT y muestra el mensaje', async () => {
    component.devolver(prestamoActivo);
    const put = http.expectOne('/api/prestamos/5/devolucion');
    expect(put.request.method).toBe('PUT');
    put.flush({ ...prestamoActivo, estado: 'DEVUELTO', libro: { ...libro, ejemplaresDisponibles: 3 } });
    responderCarga([]);
    await fixture.whenStable();

    expect(component.exito()).toContain('devuelto');
    expect(html().querySelectorAll('[data-cy="btn-devolver"]').length).toBe(0);
  });

  it('RN-04: un préstamo inexistente muestra el 404 del backend', async () => {
    component.devolver({ ...prestamoActivo, id: 99 });
    http.expectOne('/api/prestamos/99/devolucion').flush(
      { codigo: 404, error: 'No existe el préstamo 99' },
      { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();

    expect(component.error()).toBe('No existe el préstamo 99');
  });

  it('RN-02: registra un estudiante ACTIVO y lo deja seleccionado', async () => {
    component.formEstudiante.setValue({ dni: '7001', nombre: 'Luis' });

    component.registrarEstudiante();
    http.expectOne((r) => r.method === 'POST' && r.url === '/api/estudiantes')
      .flush({ id: 9, dni: '7001', nombre: 'Luis', estado: 'ACTIVO' });
    responderCarga();
    await fixture.whenStable();

    expect(component.exito()).toContain('ACTIVO');
    expect(component.formPrestamo.controls.estudianteId.value).toBe(9);
  });

  it('RN-02: DNI y nombre vacíos no se envían', () => {
    component.registrarEstudiante();

    expect(component.error()).toBe('El DNI y el nombre son obligatorios');
    http.expectNone((r) => r.method === 'POST');
  });

  it('sin conexión muestra un mensaje claro', async () => {
    component.formPrestamo.setValue({ estudianteId: 1, libroId: 1 });

    component.prestar();
    http.expectOne((r) => r.method === 'POST').error(new ProgressEvent('error'), { status: 0 });
    await fixture.whenStable();

    expect(component.error()).toBe('No hay conexión con el servidor');
  });
});
