package upeu.bibliotech_v2.model;

import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {

    public static final String ESTADO_DISPONIBLE = "DISPONIBLE";
    public static final String ESTADO_AGOTADO = "NO_DISPONIBLE";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String autor;

    @Column(name = "ejemplares_disponibles", nullable = false)
    private int ejemplaresDisponibles;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, int ejemplaresDisponibles) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }

    /** El estado no se almacena: depende de los ejemplares disponibles. */
    @Transient
    public String getEstado() {
        return ejemplaresDisponibles > 0 ? ESTADO_DISPONIBLE : ESTADO_AGOTADO;
    }

    public void prestarEjemplar() {
        ejemplaresDisponibles--;
    }

    public void devolverEjemplar() {
        ejemplaresDisponibles++;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getEjemplaresDisponibles() {
        return ejemplaresDisponibles;
    }

    public void setEjemplaresDisponibles(int ejemplaresDisponibles) {
        this.ejemplaresDisponibles = ejemplaresDisponibles;
    }
}
