package com.appcomercial.comercial;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
// Esta línea es la clave: le dice a los tests que ignoren la BD
@TestPropertySource(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
class ComercialApplicationTests {

    @Test
    void contextLoads() {
    }
}