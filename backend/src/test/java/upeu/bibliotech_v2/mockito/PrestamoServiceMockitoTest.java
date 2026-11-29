package upeu.bibliotech_v2.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · PrestamoService")
class PrestamoServiceMockitoTest {

    @Mock private EstudianteRepository estudianteRepository;
    @Mock private LibroRepository libroRepository;
    @Mock private PrestamoRepository prestamoRepository;
    @InjectMocks private PrestamoService prestamoService;

    private Libro libro(int ejemplares) {
        Libro l = new Libro("978-1", "Java", "Gosling", ejemplares);
        l.setId(10L);
        return l;
    }

    private Estudiante estudiante(String estado) {
        Estudiante e = new Estudiante("4001", "Ana", estado);
        e.setId(1L);
        return e;
    }

    @Test
    @DisplayName("Préstamo válido: verify(save) del libro y del préstamo")
    void prestamoValidoGuardaLibroYPrestamo() {
        // Arrange
        Libro libro = libro(3);
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante(Estudiante.ACTIVO)));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(0L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        prestamoService.registrarPrestamo(1L, 10L);

        // Assert
        ArgumentCaptor<Prestamo> captor = ArgumentCaptor.forClass(Prestamo.class);
        verify(prestamoRepository, times(1)).save(captor.capture());
        verify(libroRepository).save(libro);
        assertEquals(Prestamo.ACTIVO, captor.getValue().getEstado());
        assertSame(libro, captor.getValue().getLibro());
        assertEquals(2, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Libro sin ejemplares: verify(never()).save y no consulta al estudiante")
    void sinEjemplaresNoGuarda() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro(0)));

        // Act
        assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
        verifyNoInteractions(estudianteRepository);
    }

    @Test
    @DisplayName("Estudiante suspendido: verify(never()).save y no cuenta préstamos")
    void estudianteSuspendidoNoGuarda() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro(2)));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante("SUSPENDIDO")));

        // Act
        assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verify(prestamoRepository, never()).countByEstudianteIdAndEstado(anyLong(), any());
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Tercer préstamo permitido (2 activos) y cuarto rechazado (3 activos)")
    void limiteDeTresPrestamos() {
        // Arrange
        when(libroRepository.findById(10L)).thenReturn(Optional.of(libro(5)));
        when(estudianteRepository.findById(1L)).thenReturn(Optional.of(estudiante(Estudiante.ACTIVO)));
        when(prestamoRepository.countByEstudianteIdAndEstado(1L, Prestamo.ACTIVO)).thenReturn(2L, 3L);
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        prestamoService.registrarPrestamo(1L, 10L);
        assertThrows(ApiException.class, () -> prestamoService.registrarPrestamo(1L, 10L));

        // Assert
        verify(prestamoRepository, times(1)).save(any(Prestamo.class));
    }

    @Test
    @DisplayName("Devolución: verify(save) del préstamo DEVUELTO y del libro")
    void devolucionGuardaCambios() {
        // Arrange
        Libro libro = libro(0);
        Prestamo prestamo = new Prestamo(estudiante(Estudiante.ACTIVO), libro, LocalDate.now(), Prestamo.ACTIVO);
        when(prestamoRepository.findById(7L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(prestamo)).thenReturn(prestamo);

        // Act
        Prestamo resultado = prestamoService.devolverLibro(7L);

        // Assert
        verify(libroRepository).save(libro);
        verify(prestamoRepository).save(prestamo);
        assertEquals(Prestamo.DEVUELTO, resultado.getEstado());
        assertEquals(1, libro.getEjemplaresDisponibles());
    }

    @Test
    @DisplayName("Devolución de préstamo inexistente: verify(never()).save")
    void devolucionInexistenteNoGuarda() {
        // Arrange
        when(prestamoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        assertThrows(ApiException.class, () -> prestamoService.devolverLibro(99L));

        // Assert
        verify(prestamoRepository, never()).save(any());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("listar() delega en el repositorio")
    void listarDelega() {
        // Arrange
        when(prestamoRepository.findAll()).thenReturn(List.of());

        // Act
        List<Prestamo> resultado = prestamoService.listar();

        // Assert
        assertTrue(resultado.isEmpty());
        verify(prestamoRepository).findAll();
    }
}
