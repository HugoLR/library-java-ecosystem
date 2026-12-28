package com.hugo.biblioteca.prestamos;

import java.time.LocalDate;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Aquí NO devolvemos la entidad Prestamo como JSON, sino un DTO (un record plano).
 * Si serializáramos la entidad, Jackson intentaría recorrer los proxies LAZY de
 * libro y socio fuera de la transacción y fallaría (o, peor, haría consultas ocultas).
 * El DTO es además un contrato estable: puedes cambiar las tablas sin romper la API.
 *
 * (Para no alargar la etapa, el controller llama al repository directamente.
 * Es aceptable en lecturas simples; si aparecen reglas, se crea un PrestamoService.)
 */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoRepository repository;

    public PrestamoController(PrestamoRepository repository) {
        this.repository = repository;
    }

    public record PrestamoDto(Long id, String libro, String socio, LocalDate fechaPrestamo, LocalDate fechaDevolucion) {

        static PrestamoDto de(Prestamo p) {
            return new PrestamoDto(p.getId(), p.getLibro().getTitulo(), p.getSocio().getNombre(),
                    p.getFechaPrestamo(), p.getFechaDevolucion());
        }
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<PrestamoDto> listar() {
        return repository.findAllConLibroYSocio().stream().map(PrestamoDto::de).toList();
    }
}
