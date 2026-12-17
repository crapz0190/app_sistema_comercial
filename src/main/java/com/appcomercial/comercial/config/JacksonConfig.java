package com.appcomercial.comercial.config;

import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JacksonConfig {
    @Bean
    public Hibernate6Module hibernateModule() {
        // Esto le enseña a Jackson a "desenvolver" los proxies de Hibernate
        return new Hibernate6Module();
    }
}
