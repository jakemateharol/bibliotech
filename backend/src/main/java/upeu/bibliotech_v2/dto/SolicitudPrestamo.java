package upeu.bibliotech_v2.dto;

/** Cuerpo JSON de POST /api/prestamos. */
public record SolicitudPrestamo(Long estudianteId, Long libroId) {
}
