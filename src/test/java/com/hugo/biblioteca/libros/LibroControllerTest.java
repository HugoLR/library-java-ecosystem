package com.hugo.biblioteca.libros;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test de la capa web aislada. @MockitoBean reemplaza el service real por uno
 * falso (como `vi.mock(...)` en Vitest), así probamos solo la traducción HTTP:
 * rutas, JSON de entrada/salida y códigos de estado.
 */
@WebMvcTest(LibroController.class)
class LibroControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LibroService service;

    @Test
    void crearDevuelve201ConElLibro() throws Exception {
        when(service.crear("Rayuela", "Julio Cortázar"))
                .thenReturn(new Libro(1L, "Rayuela", "Julio Cortázar", false));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Rayuela", "autor": "Julio Cortázar"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.prestado").value(false));
    }

    @Test
    void prestarUnLibroYaPrestadoDevuelve409() throws Exception {
        when(service.prestar(1L)).thenThrow(new LibroYaPrestadoException(1L));

        mockMvc.perform(post("/api/libros/1/prestamo"))
                .andExpect(status().isConflict());
    }

    @Test
    void devolverUnLibroNoPrestadoDevuelve409() throws Exception {
        when(service.devolver(1L)).thenThrow(new LibroNoPrestadoException(1L));

        mockMvc.perform(post("/api/libros/1/devolucion"))
                .andExpect(status().isConflict());
    }
}
