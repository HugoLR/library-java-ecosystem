package com.hugo.biblioteca.libros;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Entidad JPA: esta clase representa una fila de la tabla `libro`.
 *
 * Ya no es un `record`. JPA necesita:
 *  - un constructor sin argumentos (para crear el objeto al leer de la BD),
 *  - poder cambiar los campos (Hibernate "rellena" el objeto y detecta cambios).
 * Por eso las entidades son clases mutables, aunque solo las cambiamos a través
 * de métodos con significado de negocio (prestar, devolver), nunca con setters sueltos.
 */
@Entity
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // la BD asigna el id (autoincremental)
    private Long id;

    private String titulo;

    private String autor;

    private boolean prestado;

    /** Solo para JPA. `protected` para que nadie más lo use. */
    protected Libro() {
    }

    public Libro(String titulo, String autor) {
        this.titulo = titulo;
        this.autor = autor;
    }

    public void prestar() {
        this.prestado = true;
    }

    public void devolver() {
        this.prestado = false;
    }

    // Getters: Jackson los usa para generar el JSON ({"id":1,"titulo":...}).
    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public boolean isPrestado() {
        return prestado;
    }
}
