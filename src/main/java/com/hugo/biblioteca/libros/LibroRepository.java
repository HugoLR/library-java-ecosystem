package com.hugo.biblioteca.libros;

import java.util.List;
import java.util.Optional;

/**
 * Capa de acceso a datos: solo sabe guardar y leer, nada de reglas de negocio.
 *
 * Es una INTERFAZ (un contrato), no una implementación. El service depende de
 * este contrato y no le importa si los datos viven en memoria, en Postgres o en
 * otro sitio. En la etapa 3 cambiaremos la implementación por JPA sin tocar el service.
 */
public interface LibroRepository {

    List<Libro> findAll();

    Optional<Libro> findById(Long id);

    Libro save(Libro libro);
}
