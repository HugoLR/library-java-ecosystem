package com.hugo.biblioteca.prestamos;

import java.time.LocalDate;

import com.hugo.biblioteca.libros.Libro;
import com.hugo.biblioteca.socios.Socio;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Registro histórico de un préstamo: qué libro, a quién y cuándo.
 *
 * @ManyToOne = "muchos préstamos apuntan a un libro". En la tabla se traduce a una
 * columna libro_id con una foreign key hacia libro.id.
 *
 * FetchType.LAZY: al cargar un Prestamo, Hibernate NO trae el Libro ni el Socio.
 * Pone en su lugar un "proxy" (un objeto vacío) que hará la consulta la primera vez
 * que lo toques. Ahorra consultas... o las multiplica si no tienes cuidado (N+1).
 * Ver docs/etapa-3.md.
 */
@Entity
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "libro_id")
    private Libro libro;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "socio_id")
    private Socio socio;

    private LocalDate fechaPrestamo;

    /** null mientras el libro no se haya devuelto. */
    private LocalDate fechaDevolucion;

    protected Prestamo() {
    }

    public Prestamo(Libro libro, Socio socio) {
        this.libro = libro;
        this.socio = socio;
        this.fechaPrestamo = LocalDate.now();
    }

    public void cerrar() {
        this.fechaDevolucion = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public Libro getLibro() {
        return libro;
    }

    public Socio getSocio() {
        return socio;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }
}
