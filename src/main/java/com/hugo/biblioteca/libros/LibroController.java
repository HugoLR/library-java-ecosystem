package com.hugo.biblioteca.libros;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Capa web: traduce HTTP <-> llamadas al service. Debe ser delgada:
 * si ves un `if` de negocio aquí, probablemente va en el service.
 */
@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService service;

    public LibroController(LibroService service) {
        this.service = service;
    }

    /** Lo que el cliente envía al crear un libro. No trae id ni estado: eso lo decide el servidor. */
    public record NuevoLibro(String titulo, String autor) {
    }

    @GetMapping
    public List<Libro> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Libro obtener(@PathVariable Long id) {
        return service.obtener(id);
    }
    
    @GetMapping("/disponibles")
    public List<Libro> listarDisponibles() {
        return service.listarDisponibles();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Libro crear(@RequestBody NuevoLibro body) {
        return service.crear(body.titulo(), body.autor());
    }

    /** Para prestar ahora hay que decir a qué socio: {"socioId": 1} */
    public record SolicitudPrestamo(Long socioId) {
    }

    @PostMapping("/{id}/prestamo")
    public Libro prestar(@PathVariable Long id, @RequestBody SolicitudPrestamo body) {
        return service.prestar(id, body.socioId());
    }

    @PostMapping("/{id}/devolucion")
    public Libro devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}
