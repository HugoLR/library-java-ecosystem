package com.hugo.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada. Es el equivalente a tu main.tsx con createRoot(...).render(<App/>).
 *
 * @SpringBootApplication activa tres cosas:
 *  - escanea este paquete (y subpaquetes) buscando clases anotadas (@RestController, @Service...)
 *  - auto-configuración: "veo Tomcat en las dependencias, levanto un servidor web"
 *  - permite declarar configuración en esta clase
 */
@SpringBootApplication
public class BibliotecaApplication {

    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
