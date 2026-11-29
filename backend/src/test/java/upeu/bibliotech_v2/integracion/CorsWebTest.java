package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.LibroController;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.service.LibroService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Hallazgo de producción: los POST desde el frontend de Render daban 403 "Invalid CORS request". */
@WebMvcTest(LibroController.class)
@TestPropertySource(properties = "app.cors.origenes=https://bibliotech-frontend-o8zi.onrender.com,http://localhost:4200")
@DisplayName("@WebMvcTest · CORS configurable por CORS_ALLOWED_ORIGINS")
class CorsWebTest {

    private static final String FRONTEND = "https://bibliotech-frontend-o8zi.onrender.com";
    private static final String JSON = "{\"isbn\":\"978-9\",\"titulo\":\"Cors\",\"autor\":\"Test\",\"ejemplaresDisponibles\":1}";

    @Autowired private MockMvc mvc;
    @MockitoBean private LibroService libroService;

    @Test
    @DisplayName("POST desde el origen permitido → 201 con Access-Control-Allow-Origin")
    void postDesdeOrigenPermitido() throws Exception {
        when(libroService.registrar(any())).thenReturn(new Libro("978-9", "Cors", "Test", 1));

        mvc.perform(post("/api/libros").header("Origin", FRONTEND)
                        .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
    }

    @Test
    @DisplayName("Preflight OPTIONS desde el origen permitido → 200")
    void preflightPermitido() throws Exception {
        mvc.perform(options("/api/libros").header("Origin", FRONTEND)
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", FRONTEND));
    }

    @Test
    @DisplayName("POST desde un origen no permitido → 403")
    void postDesdeOrigenNoPermitido() throws Exception {
        mvc.perform(post("/api/libros").header("Origin", "https://otro-sitio.example")
                        .contentType(MediaType.APPLICATION_JSON).content(JSON))
                .andExpect(status().isForbidden());
    }
}
