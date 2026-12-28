package com.hugo.biblioteca.socios;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class SocioNoEncontradoException extends RuntimeException {

    public SocioNoEncontradoException(Long id) {
        super("No existe el socio " + id);
    }
}
