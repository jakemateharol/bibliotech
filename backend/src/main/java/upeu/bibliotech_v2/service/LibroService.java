package upeu.bibliotech_v2.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upeu.bibliotech_v2.exception.ApiException;
import upeu.bibliotech_v2.model.Libro;
import upeu.bibliotech_v2.repository.LibroRepository;
import upeu.bibliotech_v2.validacion.ValidadorLibro;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    @Transactional(readOnly = true)
    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Libro buscar(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> ApiException.noEncontrado("No existe el libro " + id));
    }

    /** RN-01 */
    @Transactional
    public Libro registrar(Libro libro) {
        ValidadorLibro.validar(libro);
        String isbn = libro.getIsbn().trim();
        if (libroRepository.existsByIsbn(isbn)) {
            throw ApiException.conflicto("El ISBN " + isbn + " ya está registrado");
        }
        Libro nuevo = new Libro(isbn, libro.getTitulo().trim(), libro.getAutor().trim(),
                libro.getEjemplaresDisponibles());
        return libroRepository.save(nuevo);
    }
}
