package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.validacion.ValidadorEstudiante;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RN-02 · Registrar estudiante (JUnit, patrón AAA)")
class ValidadorEstudianteTest {

    @Test
    @DisplayName("Un estudiante con DNI y nombre es válido")
    void estudianteCompletoEsValido() {
        // Arrange
        Estudiante estudiante = new Estudiante("71234567", "Ana Torres", null);

        // Act + Assert
        assertDoesNotThrow(() -> ValidadorEstudiante.validar(estudiante));
    }

    @Test
    @DisplayName("El DNI vacío se rechaza")
    void dniVacioSeRechaza() {
        // Arrange
        Estudiante estudiante = new Estudiante(" ", "Ana Torres", null);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorEstudiante.validar(estudiante));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("El DNI es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("El DNI nulo se rechaza")
    void dniNuloSeRechaza() {
        // Arrange
        Estudiante estudiante = new Estudiante(null, "Ana Torres", null);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorEstudiante.validar(estudiante));

        // Assert
        assertEquals("El DNI es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("El nombre vacío se rechaza")
    void nombreVacioSeRechaza() {
        // Arrange
        Estudiante estudiante = new Estudiante("71234567", "", null);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorEstudiante.validar(estudiante));

        // Assert
        assertEquals("El nombre es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("Un estudiante nulo se rechaza")
    void estudianteNuloSeRechaza() {
        // Arrange
        Estudiante estudiante = null;

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorEstudiante.validar(estudiante));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    @DisplayName("Solo el estado ACTIVO cuenta como activo")
    void estadoActivo() {
        // Arrange
        Estudiante activo = new Estudiante("1", "A", "ACTIVO");
        Estudiante suspendido = new Estudiante("2", "B", "SUSPENDIDO");

        // Act + Assert
        assertTrue(activo.estaActivo());
        assertFalse(suspendido.estaActivo());
    }
}
