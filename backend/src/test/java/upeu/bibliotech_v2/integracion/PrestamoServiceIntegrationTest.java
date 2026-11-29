package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.LibroService;
import upeu.bibliotech_v2.service.PrestamoService;

import static org.junit.jupiter.api.Assertions.*;

/** Contexto Spring completo con base H2: servicios + repositorios reales y datos controlados. */
@SpringBootTest
@DisplayName("@SpringBootTest · servicios con base de datos real (H2)")
class PrestamoServiceIntegrationTest {

    @Autowired private PrestamoService prestamoService;
    @Autowired private LibroService libroService;
    @Autowired private EstudianteService estudianteService;
    @Autowired private PrestamoRepository prestamoRepository;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;

    private Estudiante estudiante;

    @BeforeEach
    void limpiarYCargarDatos() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
        estudiante = estudianteService.registrar(new Estudiante("40001", "Ana", null));
    }

    @Test
    @DisplayName("RN-03 y RN-04: prestar baja un ejemplar y devolver lo restituye")
    void prestarYDevolver() {
        // Arrange
        Libro libro = libroService.registrar(new Libro("978-10", "Java", "Gosling", 1));

        // Act
        Prestamo prestamo = prestamoService.registrarPrestamo(estudiante.getId(), libro.getId());
        int ejemplaresTrasPrestar = libroService.buscar(libro.getId()).getEjemplaresDisponibles();
        Prestamo devuelto = prestamoService.devolverLibro(prestamo.getId());

        // Assert
        assertEquals(0, ejemplaresTrasPrestar);
        assertEquals(Prestamo.DEVUELTO, devuelto.getEstado());
        assertEquals(1, libroService.buscar(libro.getId()).getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("RN-03: el cuarto préstamo activo se rechaza")
    void maximoTresPrestamos() {
        // Arrange
        Libro libro = libroService.registrar(new Libro("978-11", "Java", "Gosling", 10));
        for (int i = 0; i < 3; i++) {
            prestamoService.registrarPrestamo(estudiante.getId(), libro.getId());
        }

        // Act
        ApiException error = assertThrows(ApiException.class,
                () -> prestamoService.registrarPrestamo(estudiante.getId(), libro.getId()));

        // Assert
        assertTrue(error.getMessage().contains("3 préstamos activos"));
        assertEquals(7, libroService.buscar(libro.getId()).getEjemplaresDisponibles());
        assertEquals(3, prestamoRepository.count());
    }

    @Test
    @DisplayName("RN-01 y RN-02: la unicidad de ISBN y DNI se cumple contra la base")
    void unicidadEnBaseDeDatos() {
        // Arrange
        libroService.registrar(new Libro("978-12", "Java", "Gosling", 1));

        // Act + Assert
        assertThrows(ApiException.class, () -> libroService.registrar(new Libro("978-12", "Otro", "Otro", 1)));
        assertThrows(ApiException.class, () -> estudianteService.registrar(new Estudiante("40001", "Otra", null)));
        assertEquals(1, libroRepository.count());
        assertEquals(1, estudianteRepository.count());
    }
}
