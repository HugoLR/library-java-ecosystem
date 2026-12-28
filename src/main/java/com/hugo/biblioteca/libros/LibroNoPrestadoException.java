package com.hugo.biblioteca.libros;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Si esta excepción sale de un controller, Spring responde 409. */
@ResponseStatus(HttpStatus.CONFLICT)
public class LibroNoPrestadoException extends RuntimeException {

    public LibroNoPrestadoException(Long id) {
        super("El libro con id " + id + " no está prestado, no se puede devolver");
    }
}
