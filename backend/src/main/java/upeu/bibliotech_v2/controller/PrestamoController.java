package upeu.bibliotech_v2.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import upeu.bibliotech_v2.dto.SolicitudPrestamo;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.service.PrestamoService;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo registrar(@RequestBody SolicitudPrestamo solicitud) {
        if (solicitud == null || solicitud.estudianteId() == null || solicitud.libroId() == null) {
            throw ApiException.datoInvalido("Debe indicar estudianteId y libroId");
        }
        return prestamoService.registrarPrestamo(solicitud.estudianteId(), solicitud.libroId());
    }

    @PutMapping("/{id}/devolucion")
    public Prestamo devolver(@PathVariable Long id) {
        return prestamoService.devolverLibro(id);
    }
}
