package upeu.bibliotech_v2.validacion;

import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Estudiante;

/** RN-02: reglas de formato del estudiante. La unicidad del DNI la revisa EstudianteService. */
public final class ValidadorEstudiante {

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
    }
}
