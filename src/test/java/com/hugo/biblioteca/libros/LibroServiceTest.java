package com.hugo.biblioteca.libros;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test unitario puro: sin Spring, sin servidor. Creamos el service a mano y le
 * pasamos el repositorio que queramos. Esto es posible SOLO porque usamos
 * inyección por constructor. Corre en milisegundos.
 */
class LibroServiceTest {

    LibroService service;

    @BeforeEach
    void setUp() {
        service = new LibroService(new LibroRepositoryEnMemoria());
    }

    @Test
    void prestarMarcaElLibroComoPrestado() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");

        Libro prestado = service.prestar(libro.id());

        assertThat(prestado.prestado()).isTrue();
    }

    @Test
    void noSePuedePrestarDosVeces() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");
        service.prestar(libro.id());

        assertThatThrownBy(() -> service.prestar(libro.id()))
                .isInstanceOf(LibroYaPrestadoException.class);
    }

    @Test
    void obtenerUnLibroInexistenteFalla() {
        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(LibroNoEncontradoException.class);
    }
}
