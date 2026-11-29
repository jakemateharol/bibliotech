package upeu.bibliotech_v2.unitarias;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.validacion.ValidadorLibro;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("RN-01 · Registrar libro (JUnit, patrón AAA)")
class ValidadorLibroTest {

    private Libro libroValido() {
        return new Libro("9780132350884", "Clean Code", "Robert C. Martin", 4);
    }

    @Test
    @DisplayName("Un libro con todos sus datos es válido y queda DISPONIBLE")
    void libroCompletoEsValido() {
        // Arrange
        Libro libro = libroValido();

        // Act + Assert
        assertDoesNotThrow(() -> ValidadorLibro.validar(libro));
        assertEquals(Libro.ESTADO_DISPONIBLE, libro.getEstado());
    }

    @ParameterizedTest(name = "ISBN \"{0}\" se rechaza")
    @ValueSource(strings = {"", "   "})
    @DisplayName("El ISBN vacío se rechaza")
    void isbnVacioSeRechaza(String isbn) {
        // Arrange
        Libro libro = libroValido();
        libro.setIsbn(isbn);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(libro));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("El ISBN es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("El ISBN nulo se rechaza")
    void isbnNuloSeRechaza() {
        // Arrange
        Libro libro = libroValido();
        libro.setIsbn(null);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(libro));

        // Assert
        assertEquals("El ISBN es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("El título vacío se rechaza")
    void tituloVacioSeRechaza() {
        // Arrange
        Libro libro = libroValido();
        libro.setTitulo("");

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(libro));

        // Assert
        assertEquals("El título es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("El autor nulo se rechaza")
    void autorNuloSeRechaza() {
        // Arrange
        Libro libro = libroValido();
        libro.setAutor(null);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(libro));

        // Assert
        assertEquals("El autor es obligatorio", error.getMessage());
    }

    @Test
    @DisplayName("Valor límite: -1 ejemplares se rechaza")
    void ejemplaresNegativosSeRechazan() {
        // Arrange
        Libro libro = libroValido();
        libro.setEjemplaresDisponibles(-1);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(libro));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("Los ejemplares disponibles deben ser 0 o más", error.getMessage());
    }

    @Test
    @DisplayName("Valor límite: 0 ejemplares es válido y el libro queda NO_DISPONIBLE")
    void ceroEjemplaresEsValido() {
        // Arrange
        Libro libro = libroValido();
        libro.setEjemplaresDisponibles(0);

        // Act
        ValidadorLibro.validar(libro);

        // Assert
        assertEquals(Libro.ESTADO_AGOTADO, libro.getEstado());
    }

    @Test
    @DisplayName("Un libro nulo se rechaza")
    void libroNuloSeRechaza() {
        // Arrange
        Libro libro = null;

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(libro));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    @DisplayName("Valor límite: ISBN de 20 caracteres es válido; de 21 se rechaza con 400")
    void isbnMasLargoQueLaColumnaSeRechaza() {
        // Arrange
        Libro limite = new Libro("12345678901234567890", "Java", "Gosling", 1);
        Libro largo = new Libro("123456789012345678901", "Java", "Gosling", 1);

        // Act
        ApiException error = assertThrows(ApiException.class, () -> ValidadorLibro.validar(largo));

        // Assert
        assertDoesNotThrow(() -> ValidadorLibro.validar(limite));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        assertEquals("El ISBN no puede tener más de 20 caracteres", error.getMessage());
    }

    @Test
    @DisplayName("Un título o un autor de más de 255 caracteres se rechaza con 400")
    void tituloOAutorMasLargoQueLaColumnaSeRechaza() {
        // Arrange
        Libro tituloLargo = new Libro("978-1", "x".repeat(256), "Gosling", 1);
        Libro autorLargo = new Libro("978-1", "Java", "x".repeat(256), 1);

        // Act
        ApiException e1 = assertThrows(ApiException.class, () -> ValidadorLibro.validar(tituloLargo));
        ApiException e2 = assertThrows(ApiException.class, () -> ValidadorLibro.validar(autorLargo));

        // Assert
        assertEquals("El título y el autor no pueden tener más de 255 caracteres", e1.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, e2.getStatus());
    }
}
