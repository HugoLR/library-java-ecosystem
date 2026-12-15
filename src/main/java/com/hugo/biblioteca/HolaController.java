package com.hugo.biblioteca;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Un controller recibe peticiones HTTP, parecido a una ruta de Express o a un
 * route handler de Next.js. No lo instanciamos nosotros: Spring lo encuentra
 * gracias a @RestController, lo crea y lo registra.
 */
@RestController
public class HolaController {

    // GET /api/hola?nombre=Hugo  ->  {"mensaje":"Hola, Hugo"}
    @GetMapping("/api/hola")
    public Map<String, String> hola(@RequestParam(defaultValue = "mundo") String nombre) {
        // Devolvemos un objeto Java; Spring lo convierte a JSON automáticamente.
        return Map.of("mensaje", "Hola, " + nombre);
    }
}
