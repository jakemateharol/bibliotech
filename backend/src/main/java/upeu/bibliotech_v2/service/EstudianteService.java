package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;
import upeu.bibliotech_v2.repository.EstudianteRepository;
import upeu.bibliotech_v2.validacion.ValidadorEstudiante;

import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;

    public EstudianteService(EstudianteRepository estudianteRepository) {
        this.estudianteRepository = estudianteRepository;
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listar() {
        return estudianteRepository.findAll();
    }

    /** RN-02: el estado inicial siempre es ACTIVO, aunque el cliente envíe otro. */
    @Transactional
    public Estudiante registrar(Estudiante estudiante) {
        ValidadorEstudiante.validar(estudiante);
        String dni = estudiante.getDni().trim();
        if (estudianteRepository.existsByDni(dni)) {
            throw ApiException.conflicto("El DNI " + dni + " ya está registrado");
        }
        Estudiante nuevo = new Estudiante(dni, estudiante.getNombre().trim(), Estudiante.ACTIVO);
        return estudianteRepository.save(nuevo);
    }
}
