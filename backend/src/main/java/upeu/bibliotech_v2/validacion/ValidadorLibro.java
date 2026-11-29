package upeu.bibliotech_v2.validacion;

import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Libro;

/** RN-01: reglas de formato del libro. La unicidad del ISBN la revisa LibroService. */
public final class ValidadorLibro {

    /** Límites de las columnas (database/init.sql y @Column): si se superan, la BD fallaría con 500. */
    static final int ISBN_MAX = 20;
    static final int TEXTO_MAX = 255;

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
        if (largo(libro.getIsbn(), ISBN_MAX)) {
            throw ApiException.datoInvalido("El ISBN no puede tener más de " + ISBN_MAX + " caracteres");
        }
        if (largo(libro.getTitulo(), TEXTO_MAX) || largo(libro.getAutor(), TEXTO_MAX)) {
            throw ApiException.datoInvalido("El título y el autor no pueden tener más de " + TEXTO_MAX + " caracteres");
        }
        if (libro.getEjemplaresDisponibles() < 0) {
            throw ApiException.datoInvalido("Los ejemplares disponibles deben ser 0 o más");
        }
    }

    static boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    static boolean largo(String texto, int maximo) {
        return texto.length() > maximo;
    }
}
