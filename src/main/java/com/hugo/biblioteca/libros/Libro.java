package com.hugo.biblioteca.libros;

/**
 * Modelo de dominio: un libro de la biblioteca.
 *
 * Un "record" es una clase inmutable con constructor, getters, equals y toString
 * generados. Piensa en un `type Libro = Readonly<{...}>` de TypeScript.
 * En la etapa 3 lo convertiremos en una entidad JPA.
 */
public record Libro(Long id, String titulo, String autor, boolean prestado) {

    public Libro prestar() {
        return new Libro(id, titulo, autor, true);
    }

    public Libro devolver() {
        return new Libro(id, titulo, autor, false);
    }
}
