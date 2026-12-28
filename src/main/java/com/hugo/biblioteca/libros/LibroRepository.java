package com.hugo.biblioteca.libros;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Ya no escribimos la implementación: Spring Data JPA la genera al arrancar.
 * Al extender JpaRepository<Libro, Long> heredamos findAll, findById, save, delete...
 *
 * Y los métodos con nombres que siguen una convención se convierten en SQL:
 *   findByPrestadoFalse()  ->  select * from libro where prestado = false
 */
public interface LibroRepository extends JpaRepository<Libro, Long> {

    List<Libro> findByPrestadoFalse();
}
