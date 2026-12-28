package com.hugo.biblioteca.libros;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import com.hugo.biblioteca.TestcontainersConfiguration;
import com.hugo.biblioteca.prestamos.PrestamoRepository;
import com.hugo.biblioteca.socios.Socio;
import com.hugo.biblioteca.socios.SocioNoEncontradoException;
import com.hugo.biblioteca.socios.SocioService;

/**
 * Test de INTEGRACIÓN: el service real contra un Postgres real (Testcontainers).
 * En la etapa 2 era un test unitario con un repositorio en memoria; ahora el
 * repositorio es JPA y lo que queremos comprobar incluye el SQL que genera.
 *
 * @Transactional en un test: cada test corre en una transacción que se deshace
 * (rollback) al terminar. Así cada test empieza con la base de datos limpia.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class LibroServiceTest {

    @Autowired
    LibroService service;

    @Autowired
    SocioService socioService;

    @Autowired
    PrestamoRepository prestamoRepository;

    Socio ana;

    @BeforeEach
    void setUp() {
        ana = socioService.crear("Ana", "ana@example.com");
    }

    @Test
    void prestarMarcaElLibroComoPrestadoYRegistraElPrestamo() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");

        Libro prestado = service.prestar(libro.getId(), ana.getId());

        assertThat(prestado.isPrestado()).isTrue();
        assertThat(prestamoRepository.findByLibroIdAndFechaDevolucionIsNull(libro.getId())).isPresent();
    }

    @Test
    void noSePuedePrestarDosVeces() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");
        service.prestar(libro.getId(), ana.getId());

        assertThatThrownBy(() -> service.prestar(libro.getId(), ana.getId()))
                .isInstanceOf(LibroYaPrestadoException.class);
    }

    @Test
    void noSePuedePrestarASocioInexistente() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");

        assertThatThrownBy(() -> service.prestar(libro.getId(), 999L))
                .isInstanceOf(SocioNoEncontradoException.class);
    }

    @Test
    void devolverMarcaElLibroComoDisponibleYCierraElPrestamo() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");
        service.prestar(libro.getId(), ana.getId());

        Libro devuelto = service.devolver(libro.getId());

        assertThat(devuelto.isPrestado()).isFalse();
        assertThat(prestamoRepository.findByLibroIdAndFechaDevolucionIsNull(libro.getId())).isEmpty();
    }

    @Test
    void noSePuedeDevolverUnLibroNoPrestado() {
        Libro libro = service.crear("Rayuela", "Julio Cortázar");

        assertThatThrownBy(() -> service.devolver(libro.getId()))
                .isInstanceOf(LibroNoPrestadoException.class);
    }

    @Test
    void obtenerUnLibroInexistenteFalla() {
        assertThatThrownBy(() -> service.obtener(99L))
                .isInstanceOf(LibroNoEncontradoException.class);
    }

    @Test
    void soloListarDisponibles() {
        Libro rayuela = service.crear("Rayuela", "Julio Cortázar");
        service.crear("El mundo de Sofía", "Jostein Gaarder");
        service.prestar(rayuela.getId(), ana.getId());

        List<Libro> disponibles = service.listarDisponibles();

        assertThat(disponibles)
                .extracting(Libro::getTitulo)
                .containsExactly("El mundo de Sofía");
    }
}
