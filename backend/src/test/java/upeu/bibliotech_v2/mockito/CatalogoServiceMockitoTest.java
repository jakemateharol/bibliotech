package upeu.bibliotech_v2.mockito;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito · LibroService y EstudianteService")
class CatalogoServiceMockitoTest {

    @Mock private LibroRepository libroRepository;
    @Mock private EstudianteRepository estudianteRepository;

    @Test
    @DisplayName("RN-01: libro válido se guarda con el ISBN sin espacios")
    void registraLibro() {
        // Arrange
        LibroService service = new LibroService(libroRepository);
        when(libroRepository.existsByIsbn("978-9")).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Libro creado = service.registrar(new Libro(" 978-9 ", "TDD", "Beck", 2));

        // Assert
        assertEquals("978-9", creado.getIsbn());
        verify(libroRepository).save(any(Libro.class));
    }

    @Test
    @DisplayName("RN-01: ISBN repetido → 409 y never(save)")
    void isbnRepetido() {
        // Arrange
        LibroService service = new LibroService(libroRepository);
        when(libroRepository.existsByIsbn("978-9")).thenReturn(true);

        // Act
        ApiException error = assertThrows(ApiException.class,
                () -> service.registrar(new Libro("978-9", "TDD", "Beck", 2)));

        // Assert
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        verify(libroRepository, never()).save(any());
    }

    @Test
    @DisplayName("RN-01: datos inválidos no llegan al repositorio")
    void libroInvalidoNoConsultaRepositorio() {
        // Arrange
        LibroService service = new LibroService(libroRepository);

        // Act
        assertThrows(ApiException.class, () -> service.registrar(new Libro("978-9", "", "Beck", 2)));

        // Assert
        verify(libroRepository, never()).existsByIsbn(anyString());
        verifyNoMoreInteractions(libroRepository);
    }

    @Test
    @DisplayName("buscar(): existente lo devuelve, inexistente → 404")
    void buscarLibro() {
        // Arrange
        LibroService service = new LibroService(libroRepository);
        Libro libro = new Libro("978-9", "TDD", "Beck", 2);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(libroRepository.findById(2L)).thenReturn(Optional.empty());
        when(libroRepository.findAll()).thenReturn(List.of(libro));

        // Act + Assert
        assertSame(libro, service.buscar(1L));
        assertEquals(HttpStatus.NOT_FOUND, assertThrows(ApiException.class, () -> service.buscar(2L)).getStatus());
        assertEquals(1, service.listar().size());
    }

    @Test
    @DisplayName("RN-02: el estudiante se guarda siempre como ACTIVO")
    void registraEstudianteActivo() {
        // Arrange
        EstudianteService service = new EstudianteService(estudianteRepository);
        when(estudianteRepository.existsByDni("7001")).thenReturn(false);
        when(estudianteRepository.save(any(Estudiante.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.registrar(new Estudiante("7001", "Luis", "SUSPENDIDO"));

        // Assert
        ArgumentCaptor<Estudiante> captor = ArgumentCaptor.forClass(Estudiante.class);
        verify(estudianteRepository).save(captor.capture());
        assertEquals(Estudiante.ACTIVO, captor.getValue().getEstado());
    }

    @Test
    @DisplayName("RN-02: DNI repetido → 409 y never(save)")
    void dniRepetido() {
        // Arrange
        EstudianteService service = new EstudianteService(estudianteRepository);
        when(estudianteRepository.existsByDni("7001")).thenReturn(true);

        // Act
        assertThrows(ApiException.class, () -> service.registrar(new Estudiante("7001", "Luis", null)));

        // Assert
        verify(estudianteRepository, never()).save(any());
    }

    @Test
    @DisplayName("listar estudiantes delega en el repositorio")
    void listarEstudiantes() {
        // Arrange
        EstudianteService service = new EstudianteService(estudianteRepository);
        when(estudianteRepository.findAll()).thenReturn(List.of());

        // Act + Assert
        assertTrue(service.listar().isEmpty());
        verify(estudianteRepository).findAll();
    }
}
