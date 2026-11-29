package upeu.bibliotech_v2.validacion;

import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;

/** RN-02: reglas de formato del estudiante. La unicidad del DNI la revisa EstudianteService. */
public final class ValidadorEstudiante {

    /** Límite de la columna dni (database/init.sql y @Column). */
    static final int DNI_MAX = 15;

    private ValidadorEstudiante() {
    }

    public static void validar(Estudiante estudiante) {
        if (estudiante == null) {
            throw ApiException.datoInvalido("Debe enviar los datos del estudiante");
        }
        if (ValidadorLibro.vacio(estudiante.getDni())) {
            throw ApiException.datoInvalido("El DNI es obligatorio");
        }
        if (ValidadorLibro.vacio(estudiante.getNombre())) {
            throw ApiException.datoInvalido("El nombre es obligatorio");
        }
        if (ValidadorLibro.largo(estudiante.getDni(), DNI_MAX)) {
            throw ApiException.datoInvalido("El DNI no puede tener más de " + DNI_MAX + " caracteres");
        }
        if (ValidadorLibro.largo(estudiante.getNombre(), ValidadorLibro.TEXTO_MAX)) {
            throw ApiException.datoInvalido("El nombre no puede tener más de " + ValidadorLibro.TEXTO_MAX + " caracteres");
        }
    }
}
