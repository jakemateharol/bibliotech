package upeu.bibliotech_v2.unitarias;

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

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Camino básico de PrestamoService.devolverLibro(). V(G) = 3. */
@ExtendWith(MockitoExtension.class)
@DisplayName("Camino básico · devolverLibro() · V(G)=3")
class CaminoBasicoDevolverLibroTest {

    @Mock private EstudianteRepository estudianteRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private PrestamoRepository prestamoRepository;
    @InjectMocks private PrestamoService prestamoService;

    private Prestamo prestamo(String estado, Libro libro) {
        Prestamo p = new Prestamo(new Estudiante("4001", "Ana", Estudiante.ACTIVO), libro, LocalDate.now(), estado);
        p.setId(5L);
        return p;
    }

    @Test
    @DisplayName("Camino 1 · 1-2-F: el préstamo no existe → 404")
    void camino1PrestamoNoExiste() {
        // Arrange
        when(prestamoRepository.findById(5L)).thenReturn(Optional.empty());

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.devolverLibro(5L));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, error.getStatus());
    }

    @Test
    @DisplayName("Camino 2 · 1-3-4-F: el préstamo ya fue DEVUELTO → 409")
    void camino2YaDevuelto() {
        // Arrange
        Libro libro = new Libro("978-1", "Java", "Gosling", 1);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo(Prestamo.DEVUELTO, libro)));

        // Act
        ApiException error = assertThrows(ApiException.class, () -> prestamoService.devolverLibro(5L));

        // Assert
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Camino 3 · 1-3-5-F: préstamo ACTIVO → DEVUELTO y sube un ejemplar")
    void camino3DevolucionCorrecta() {
        // Arrange
        Libro libro = new Libro("978-1", "Java", "Gosling", 0);
        when(prestamoRepository.findById(5L)).thenReturn(Optional.of(prestamo(Prestamo.ACTIVO, libro)));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Prestamo devuelto = prestamoService.devolverLibro(5L);

        // Assert
        assertEquals(Prestamo.DEVUELTO, devuelto.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
        assertEquals(Libro.ESTADO_DISPONIBLE, libro.getEstado());
    }
}
