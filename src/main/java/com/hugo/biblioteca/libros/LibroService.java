package com.hugo.biblioteca.libros;

import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Capa de negocio: aquí viven las reglas ("no se presta un libro ya prestado").
 * No sabe nada de HTTP (ni JSON, ni códigos de estado) ni de cómo se guardan los datos.
 *
 * Inyección de dependencias por constructor: el service PIDE un LibroRepository
 * y Spring se lo pasa al crearlo. Nunca hacemos `new LibroRepositoryEnMemoria()`.
 * Es como recibir algo por props o por un Context en lugar de importarlo a fuego.
 * Gracias a eso, en un test podemos pasarle un repositorio falso.
 */
@Service
public class LibroService {

    private final LibroRepository repository;

    public LibroService(LibroRepository repository) {
        this.repository = repository;
    }

    public List<Libro> listar() {
        return repository.findAll();
    }

    public Libro obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new LibroNoEncontradoException(id));
    }
    
    public List<Libro> listarDisponibles() {
        return repository.findAll().stream()
            .filter(libro -> !libro.prestado())
            .toList();
    }

    public Libro crear(String titulo, String autor) {
        return repository.save(new Libro(null, titulo, autor, false));
    }

    public Libro prestar(Long id) {
        Libro libro = obtener(id);
        if (libro.prestado()) {
            throw new LibroYaPrestadoException(id);
        }
        
        return repository.save(libro.prestar());
    }

    public Libro devolver(Long id) {
        Libro libro = obtener(id);
        if (!libro.prestado()) {
            throw new LibroNoPrestadoException(id);
        }
        return repository.save(libro.devolver());
    }
}
