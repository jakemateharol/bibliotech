package upeu.bibliotech_v2.validacion;

import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Libro;

/** RN-01: reglas de formato del libro. La unicidad del ISBN la revisa LibroService. */
public final class ValidadorLibro {

    private ValidadorLibro() {
    }

    public static void validar(Libro libro) {
        if (libro == null) {
            throw ApiException.datoInvalido("Debe enviar los datos del libro");
        }
        if (vacio(libro.getIsbn())) {
            throw ApiException.datoInvalido("El ISBN es obligatorio");
        }
        if (vacio(libro.getTitulo())) {
            throw ApiException.datoInvalido("El título es obligatorio");
        }
        if (vacio(libro.getAutor())) {
            throw ApiException.datoInvalido("El autor es obligatorio");
        }
        if (libro.getEjemplaresDisponibles() < 0) {
            throw ApiException.datoInvalido("Los ejemplares disponibles deben ser 0 o más");
        }
    }

    static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }
}
