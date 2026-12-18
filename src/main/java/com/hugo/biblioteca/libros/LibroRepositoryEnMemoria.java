package com.hugo.biblioteca.libros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

/**
 * Implementación temporal que guarda los libros en un Map en memoria.
 * Se pierde todo al reiniciar: es justo el problema que resolverá la etapa 3.
 *
 * @Repository le dice a Spring: "crea UNA instancia de esto y dásela a quien
 * pida un LibroRepository".
 *
 * Ojo al ConcurrentHashMap y al AtomicLong: este objeto es único (singleton) y
 * lo usan a la vez todas las peticiones, cada una en su propio hilo. Un HashMap
 * normal podría corromperse. En frontend casi nunca piensas en esto; en backend, siempre.
 */
@Repository
public class LibroRepositoryEnMemoria implements LibroRepository {

    private final Map<Long, Libro> libros = new ConcurrentHashMap<>();
    private final AtomicLong secuencia = new AtomicLong();

    @Override
    public List<Libro> findAll() {
        return new ArrayList<>(libros.values());
    }

    @Override
    public Optional<Libro> findById(Long id) {
        return Optional.ofNullable(libros.get(id));
    }

    @Override
    public Libro save(Libro libro) {
        Libro guardado = libro.id() == null
                ? new Libro(secuencia.incrementAndGet(), libro.titulo(), libro.autor(), libro.prestado())
                : libro;
        libros.put(guardado.id(), guardado);
        return guardado;
    }
}
