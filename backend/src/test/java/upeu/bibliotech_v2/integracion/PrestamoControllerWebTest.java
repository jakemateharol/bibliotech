package upeu.bibliotech_v2.integracion;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import upeu.bibliotech_v2.controller.EstudianteController;
import upeu.bibliotech_v2.controller.PrestamoController;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.service.EstudianteService;
import upeu.bibliotech_v2.service.PrestamoService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({PrestamoController.class, EstudianteController.class})
@DisplayName("@WebMvcTest · /api/prestamos y /api/estudiantes")
class PrestamoControllerWebTest {

    @Autowired private MockMvc mvc;
    @MockitoBean private PrestamoService prestamoService;
    @MockitoBean private EstudianteService estudianteService;

    private Prestamo prestamo(String estado) {
        Prestamo p = new Prestamo(new Estudiante("4001", "Ana", "ACTIVO"), new Libro("978-1", "Java", "Gosling", 1),
                LocalDate.of(2026, 11, 28), estado);
        p.setId(8L);
        return p;
    }

    @Test
    @DisplayName("POST /api/prestamos válido → 201")
    void registrarDevuelve201() throws Exception {
        // Arrange
        when(prestamoService.registrarPrestamo(1L, 1L)).thenReturn(prestamo(Prestamo.ACTIVO));

        // Act + Assert
        mvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
    }

    @Test
    @DisplayName("POST /api/prestamos sin libroId → 400 y no llama al servicio")
    void registrarIncompletoDevuelve400() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content("{\"estudianteId\":1}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(prestamoService);
    }

    @Test
    @DisplayName("POST /api/prestamos sin estudianteId → 400 y no llama al servicio")
    void registrarSinEstudianteDevuelve400() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content("{\"libroId\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Debe indicar estudianteId y libroId"));
        verifyNoInteractions(prestamoService);
    }

    @Test
    @DisplayName("POST /api/prestamos con cuerpo null → 400 y no llama al servicio")
    void registrarCuerpoNullDevuelve400() throws Exception {
        // Act + Assert
        mvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON).content("null"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(prestamoService);
    }

    @Test
    @DisplayName("POST /api/prestamos libro sin ejemplares → 409")
    void sinEjemplaresDevuelve409() throws Exception {
        // Arrange
        when(prestamoService.registrarPrestamo(1L, 3L))
                .thenThrow(ApiException.conflicto("El libro no tiene ejemplares disponibles"));

        // Act + Assert
        mvc.perform(post("/api/prestamos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estudianteId\":1,\"libroId\":3}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("El libro no tiene ejemplares disponibles"));
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion → 200 DEVUELTO")
    void devolverDevuelve200() throws Exception {
        // Arrange
        when(prestamoService.devolverLibro(8L)).thenReturn(prestamo(Prestamo.DEVUELTO));

        // Act + Assert
        mvc.perform(put("/api/prestamos/8/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("DEVUELTO"));
    }

    @Test
    @DisplayName("PUT /api/prestamos/{id}/devolucion inexistente → 404")
    void devolverInexistenteDevuelve404() throws Exception {
        // Arrange
        when(prestamoService.devolverLibro(99L)).thenThrow(ApiException.noEncontrado("No existe el préstamo 99"));

        // Act + Assert
        mvc.perform(put("/api/prestamos/99/devolucion"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe el préstamo 99"));
    }

    @Test
    @DisplayName("GET /api/prestamos → 200")
    void listarDevuelve200() throws Exception {
        // Arrange
        when(prestamoService.listar()).thenReturn(List.of(prestamo(Prestamo.ACTIVO)));

        // Act + Assert
        mvc.perform(get("/api/prestamos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(8));
    }

    @Test
    @DisplayName("POST /api/estudiantes → 201 y GET → 200")
    void estudiantes() throws Exception {
        // Arrange
        Estudiante creado = new Estudiante("7001", "Luis", "ACTIVO");
        creado.setId(5L);
        when(estudianteService.registrar(any(Estudiante.class))).thenReturn(creado);
        when(estudianteService.listar()).thenReturn(List.of(creado));

        // Act + Assert
        mvc.perform(post("/api/estudiantes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\":\"7001\",\"nombre\":\"Luis\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACTIVO"));
        mvc.perform(get("/api/estudiantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].dni").value("7001"));
    }
}
