package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.PrestamoService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Camino básico de PrestamoService.registrarPrestamo(). V(G) = 6 (ver docs/camino-basico.md).
 * Un caso de prueba por cada camino independiente.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Camino básico · registrarPrestamo() · V(G)=6")
class CaminoBasicoRegistrarPrestamoTest {

    @Mock private EstudianteRepository estudianteRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private PrestamoRepository prestamoRepository;
    @InjectMocks private PrestamoService prestamoService;

    private Libro libro;
    private Estudiante estudiante;

    @BeforeEach
    void preparar() {
        libro = new Libro("978-1", "Java", "Gosling", 2);
        libro.setId(10L);
        estudiante = new Estudiante("4001", "Ana", Estudiante.ACTIVO);
        estudiante.setId(1L);
    }

    @Test
    @DisplayName("Camino 1 · 1-2-F: el libro no existe → 404")
    void camino1LibroNoExiste() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.empty());

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    @DisplayName("Camino 2 · 1-3-4-F: el libro no tiene ejemplares → 409")
    void camino2SinEjemplares() {
        // Arrange
        libro.setEjemplaresDisponibles(0);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals("El libro no tiene ejemplares disponibles", error.getMessage());
    }

    @Test
    @DisplayName("Camino 3 · 1-3-5-6-F: el estudiante no existe → 404")
    void camino3EstudianteNoExiste() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    @DisplayName("Camino 4 · 1-3-5-7-8-F: el estudiante no está ACTIVO → 409")
    void camino4EstudianteNoActivo() {
        // Arrange
        estudiante.setEstado("SUSPENDIDO");
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        assertEquals("El estudiante no está ACTIVO", error.getMessage());
    }

    @Test
    @DisplayName("Camino 5 · 1-3-5-7-9-10-F: ya tiene 3 préstamos activos → 409")
    void camino5LimiteDePrestamos() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(3L);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Camino 6 · 1-3-5-7-9-11-F: todo válido → préstamo ACTIVO y baja un ejemplar")
    void camino6PrestamoRegistrado() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(2L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo prestamo = prestamoService.registrarPrestamo(1L, 10L);

        // Assert
        assertEquals(Prestamo.ACTIVO, prestamo.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertNotNull(prestamo.getFechaPrestamo());
    }
}
