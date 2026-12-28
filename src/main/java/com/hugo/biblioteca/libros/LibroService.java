package com.hugo.biblioteca.libros;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hugo.biblioteca.prestamos.Prestamo;
import com.hugo.biblioteca.prestamos.PrestamoRepository;
import com.hugo.biblioteca.socios.Socio;
import com.hugo.biblioteca.socios.SocioService;

/**
 * Capa de negocio. Fíjate en @Transactional: cada método público se ejecuta dentro
 * de una transacción de base de datos. O se guarda TODO lo que hizo el método, o
 * NADA (si se lanza una excepción, se hace rollback).
 *
 * `readOnly = true` a nivel de clase es el valor por defecto (solo lecturas);
 * los métodos que escriben lo sobrescriben con @Transactional a secas.
 */
@Service
@Transactional(readOnly = true)
public class LibroService {

    private final LibroRepository repository;
    private final PrestamoRepository prestamoRepository;
    private final SocioService socioService;

    public LibroService(LibroRepository repository, PrestamoRepository prestamoRepository, SocioService socioService) {
        this.repository = repository;
        this.prestamoRepository = prestamoRepository;
        this.socioService = socioService;
    }

    public List<Libro> listar() {
        return repository.findAll();
    }

    public Libro obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new LibroNoEncontradoException(id));
    }

    /** Antes filtrábamos en Java; ahora el filtro lo hace la base de datos (WHERE). */
    public List<Libro> listarDisponibles() {
        return repository.findByPrestadoFalse();
    }

    @Transactional
    public Libro crear(String titulo, String autor) {
        return repository.save(new Libro(titulo, autor));
    }

    @Transactional
    public Libro prestar(Long id, Long socioId) {
        Libro libro = obtener(id);
        if (libro.isPrestado()) {
            throw new LibroYaPrestadoException(id);
        }
        Socio socio = socioService.obtener(socioId);

        libro.prestar();
        prestamoRepository.save(new Prestamo(libro, socio));

        // ¿Y el repository.save(libro)? No hace falta: `libro` es una entidad "gestionada".
        // Hibernate recuerda cómo estaba al leerla y, al cerrar la transacción,
        // genera el UPDATE por los campos que cambiaron ("dirty checking").
        return libro;
    }

    @Transactional
    public Libro devolver(Long id) {
        Libro libro = obtener(id);
        if (!libro.isPrestado()) {
            throw new LibroNoPrestadoException(id);
        }
        Prestamo prestamo = prestamoRepository.findByLibroIdAndFechaDevolucionIsNull(id)
                .orElseThrow(() -> new IllegalStateException("Libro " + id + " marcado como prestado sin préstamo activo"));

        prestamo.cerrar();
        libro.devolver();
        return libro;
    }
}
