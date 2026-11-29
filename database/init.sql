-- BiblioTech V2 · esquema y datos iniciales (PostgreSQL)
-- El estado del libro NO se guarda: se calcula (ejemplares_disponibles > 0 = DISPONIBLE).

CREATE TABLE IF NOT EXISTS estudiantes (
    id      BIGSERIAL PRIMARY KEY,
    dni     VARCHAR(15)  NOT NULL UNIQUE,
    nombre  VARCHAR(255) NOT NULL,
    estado  VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO'
);

CREATE TABLE IF NOT EXISTS libros (
    id                     BIGSERIAL PRIMARY KEY,
    isbn                   VARCHAR(20)  NOT NULL UNIQUE,
    titulo                 VARCHAR(255) NOT NULL,
    autor                  VARCHAR(255) NOT NULL,
    ejemplares_disponibles INTEGER      NOT NULL CHECK (ejemplares_disponibles >= 0)
);

CREATE TABLE IF NOT EXISTS prestamos (
    id             BIGSERIAL PRIMARY KEY,
    fecha_prestamo DATE        NOT NULL,
    estado         VARCHAR(20) NOT NULL,
    estudiante_id  BIGINT      NOT NULL REFERENCES estudiantes(id),
    libro_id       BIGINT      NOT NULL REFERENCES libros(id)
);

INSERT INTO estudiantes (id, dni, nombre, estado) VALUES
    (1, '40000001', 'Juan Perez', 'ACTIVO'),
    (2, '40000002', 'Maria Quispe', 'ACTIVO'),
    (3, '40000003', 'Carlos Mamani', 'SUSPENDIDO')
ON CONFLICT (id) DO NOTHING;

INSERT INTO libros (id, isbn, titulo, autor, ejemplares_disponibles) VALUES
    (1, '9780132350884', 'Programacion en Java', 'James Gosling', 5),
    (2, '9781491999830', 'Desarrollo Web con Angular', 'Equipo Angular', 3),
    (3, '9780000000001', 'Bases de Datos', 'Autor de prueba', 0)
ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('estudiantes', 'id'), (SELECT MAX(id) FROM estudiantes));
SELECT setval(pg_get_serial_sequence('libros', 'id'), (SELECT MAX(id) FROM libros));
