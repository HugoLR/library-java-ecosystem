package com.hugo.biblioteca;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * @WebMvcTest levanta solo la capa web (no toda la app), parecido a renderizar
 * un componente aislado con Testing Library en vez de abrir el navegador.
 */
@WebMvcTest(HolaController.class)
class HolaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void saludaPorDefecto() throws Exception {
        mockMvc.perform(get("/api/hola"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Hola, mundo"));
    }

    @Test
    void saludaPorNombre() throws Exception {
        mockMvc.perform(get("/api/hola").param("nombre", "Hugo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Hola, Hugo"));
    }
}
