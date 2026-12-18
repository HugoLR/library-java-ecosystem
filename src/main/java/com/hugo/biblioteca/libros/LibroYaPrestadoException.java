package com.hugo.biblioteca.libros;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Regla de negocio rota: se responde 409 Conflict. */
@ResponseStatus(HttpStatus.CONFLICT)
public class LibroYaPrestadoException extends RuntimeException {

    public LibroYaPrestadoException(Long id) {
        super("El libro " + id + " ya está prestado");
    }
}
