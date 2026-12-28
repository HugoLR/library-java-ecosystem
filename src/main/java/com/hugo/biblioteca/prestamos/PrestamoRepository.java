package com.hugo.biblioteca.prestamos;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    /** Préstamo activo de un libro: el que aún no tiene fecha de devolución. */
    Optional<Prestamo> findByLibroIdAndFechaDevolucionIsNull(Long libroId);

    /**
     * Todos los préstamos con su libro y su socio en UNA sola consulta.
     * `join fetch` le dice a Hibernate: "trae también estas relaciones ahora",
     * en lugar de dejar proxies LAZY que dispararían una consulta cada uno.
     * Esto es JPQL: parece SQL, pero habla de clases y atributos, no de tablas.
     */
    @Query("select p from Prestamo p join fetch p.libro join fetch p.socio order by p.id")
    List<Prestamo> findAllConLibroYSocio();
}
