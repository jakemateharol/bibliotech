package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Aplicación completa (controladores + servicios + JPA + H2) recorrida por HTTP. */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("@SpringBootTest · API de extremo a extremo")
class BibliotechApiIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private PrestamoRepository prestamoRepository;
    @Autowired private LibroRepository libroRepository;
    @Autowired private EstudianteRepository estudianteRepository;

    @BeforeEach
    void limpiar() {
        prestamoRepository.deleteAll();
        libroRepository.deleteAll();
        estudianteRepository.deleteAll();
    }

    private long crear(String url, String json) throws Exception {
        MvcResult r = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn();
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(r.getResponse().getContentAsString());
        if (!m.find()) {
            throw new IllegalStateException("La respuesta no contiene id");
        }
        return Long.parseLong(m.group(1));
    }

    @Test
    @DisplayName("Libro → estudiante → préstamo → devolución por HTTP")
    void flujoCompleto() throws Exception {
        // Arrange
        long libroId = crear("/api/libros", "{\"isbn\":\"978-50\",\"titulo\":\"Java\",\"autor\":\"G\",\"ejemplaresDisponibles\":1}");
        long estudianteId = crear("/api/estudiantes", "{\"dni\":\"50001\",\"nombre\":\"Ana\"}");

        // Act
        long prestamoId = crear("/api/prestamos", "{\"estudianteId\":" + estudianteId + ",\"libroId\":" + libroId + "}");

        // Assert
        mvc.perform(get("/api/libros/" + libroId))
                .andExpect(jsonPath("$.ejemplaresDisponibles").value(0))
                .andExpect(jsonPath("$.estado").value("NO_DISPONIBLE"));
        mvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
        mvc.perform(put("/api/prestamos/" + prestamoId + "/devolucion"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Errores reales: 400, 404 y 409")
    void codigosDeError() throws Exception {
        // Arrange
        crear("/api/libros", "{\"isbn\":\"978-51\",\"titulo\":\"Java\",\"autor\":\"G\",\"ejemplaresDisponibles\":0}");

        // Act + Assert
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-52\",\"titulo\":\"X\",\"autor\":\"Y\",\"ejemplaresDisponibles\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"isbn\":\"978-51\",\"titulo\":\"X\",\"autor\":\"Y\",\"ejemplaresDisponibles\":1}"))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/prestamos/999999/devolucion"))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":999999}"))
                .andExpect(status().isNotFound());
    }
}
