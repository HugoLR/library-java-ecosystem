package com.hugo.biblioteca;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Para los tests, un Postgres real en Docker que se crea al empezar y se tira al acabar.
 * @ServiceConnection hace que Spring use este contenedor como base de datos
 * sin que tengamos que escribir URL ni contraseñas.
 *
 * ¿Por qué no una base de datos en memoria (H2)? Porque se comporta distinto a
 * Postgres en muchos detalles. Probar contra lo mismo que corre en producción
 * evita sorpresas.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:17-alpine");
    }
}
