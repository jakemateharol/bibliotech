package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.LibroController;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.LibroService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LibroController.class)
@DisplayName("@WebMvcTest · /api/libros")
class LibroControllerWebTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private LibroService libroService;

    @Test
    @DisplayName("GET /api/libros → 200 con el estado calculado")
    void listarDevuelve200() throws Exception {
        // Arrange
        when(libroService.listar()).thenReturn(List.of(new Libro("978-1", "Java", "Gosling", 0)));

        // Act + Assert
        mvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isbn").value("978-1"))
                .andExpect(jsonPath("$[0].estado").value("NO_DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros válido → 201")
    void registrarDevuelve201() throws Exception {
        // Arrange
        Libro creado = new Libro("978-2", "TDD", "Beck", 3);
        creado.setId(4L);
        when(libroService.registrar(any(Libro.class))).thenReturn(creado);

        // Act + Assert
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-2\",\"titulo\":\"TDD\",\"autor\":\"Beck\",\"ejemplaresDisponibles\":3}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.estado").value("DISPONIBLE"));
    }

    @Test
    @DisplayName("POST /api/libros sin ISBN → 400 con mensaje")
    void registrarSinIsbnDevuelve400() throws Exception {
        // Arrange
        when(libroService.registrar(any(Libro.class))).thenThrow(ApiException.datoInvalido("El ISBN es obligatorio"));

        // Act + Assert
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"TDD\",\"autor\":\"Beck\",\"ejemplaresDisponibles\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El ISBN es obligatorio"));
    }

    @Test
    @DisplayName("POST /api/libros con JSON mal formado → 400 sin llamar al servicio")
    void jsonMalFormadoDevuelve400() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{isbn:"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(libroService);
    }

    @Test
    @DisplayName("POST /api/libros con ISBN repetido → 409")
    void isbnRepetidoDevuelve409() throws Exception {
        // Arrange
        when(libroService.registrar(any(Libro.class))).thenThrow(ApiException.conflicto("El ISBN 978-1 ya está registrado"));

        // Act + Assert
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-1\",\"titulo\":\"X\",\"autor\":\"Y\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("GET /api/libros/{id} inexistente → 404")
    void buscarInexistenteDevuelve404() throws Exception {
        // Arrange
        when(libroService.buscar(99L)).thenThrow(ApiException.noEncontrado("No existe el libro 99"));

        // Act + Assert
        mvc.perform(get("/api/libros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value(404));
    }
}
