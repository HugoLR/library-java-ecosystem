package com.hugo.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * El test más simple y uno de los más útiles: arranca la app COMPLETA.
 * Si falta un bean (como cuando quitaste @Repository en la etapa 2), una
 * entidad está mal mapeada o la configuración es inválida, este test falla.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class BibliotecaApplicationTests {

    @Test
    void laAppArranca() {
    }
}
