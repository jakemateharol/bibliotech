package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.model.Prestamo;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.repository.PrestamoRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    public static final int LIMITE_PRESTAMOS_ACTIVOS = 3;

    private final EstudianteRepository estudianteRepository;
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public PrestamoService(EstudianteRepository estudianteRepository,
                           LibroRepository libroRepository,
                           PrestamoRepository prestamoRepository) {
        this.estudianteRepository = estudianteRepository;
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional(readOnly = true)
    public List<Prestamo> listar() {
        return prestamoRepository.findAll();
    }

    /**
     * RN-03. Grafo de flujo (docs/camino-basico.md):
     * P1 ¿libro existe? · P2 ¿ejemplares > 0? · P3 ¿estudiante existe? · P4 ¿ACTIVO? · P5 ¿activos < 3?
     * V(G) = 5 decisiones + 1 = 6 caminos independientes.
     */
    @Transactional
    public Prestamo registrarPrestamo(Long estudianteId, Long libroId) {
        Libro libro = libroRepository.findById(libroId).orElse(null);
        if (libro == null) {                                                     // P1
            throw ApiException.noEncontrado("No existe el libro " + libroId);
        }
        if (libro.getEjemplaresDisponibles() <= 0) {                             // P2
            throw ApiException.conflicto("El libro no tiene ejemplares disponibles");
        }
        Estudiante estudiante = estudianteRepository.findById(estudianteId).orElse(null);
        if (estudiante == null) {                                                // P3
            throw ApiException.noEncontrado("No existe el estudiante " + estudianteId);
        }
        if (!estudiante.estaActivo()) {                                          // P4
            throw ApiException.conflicto("El estudiante no está ACTIVO");
        }
        long activos = prestamoRepository.countByEstudianteIdAndEstado(estudianteId, Prestamo.ACTIVO);
        if (activos >= LIMITE_PRESTAMOS_ACTIVOS) {                               // P5
            throw ApiException.conflicto("El estudiante ya tiene " + LIMITE_PRESTAMOS_ACTIVOS + " préstamos activos");
        }
        libro.prestarEjemplar();
        libroRepository.save(libro);
        return prestamoRepository.save(new Prestamo(estudiante, libro, LocalDate.now(), Prestamo.ACTIVO));
    }

    /**
     * RN-04. P1 ¿préstamo existe? · P2 ¿está ACTIVO?  →  V(G) = 3.
     */
    @Transactional
    public Prestamo devolverLibro(Long prestamoId) {
        Prestamo prestamo = prestamoRepository.findById(prestamoId).orElse(null);
        if (prestamo == null) {                                                  // P1
            throw ApiException.noEncontrado("No existe el préstamo " + prestamoId);
        }
        if (!prestamo.estaActivo()) {                                            // P2
            throw ApiException.conflicto("El préstamo ya fue devuelto");
        }
        Libro libro = prestamo.getLibro();
        libro.devolverEjemplar();
        libroRepository.save(libro);
        prestamo.setEstado(Prestamo.DEVUELTO);
        return prestamoRepository.save(prestamo);
    }
}
