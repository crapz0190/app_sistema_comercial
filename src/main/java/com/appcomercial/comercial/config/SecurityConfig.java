package com.appcomercial.comercial.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. HABILITAMOS CORS Y LE PASAMOS NUESTRA CONFIGURACIÓN
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        //.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Permite acceso público a todos los archivos estáticos y a la raíz
                        // 1. Usamos AntPathRequestMatcher para archivos estáticos con globbing complejo
                        .requestMatchers(
                                new AntPathRequestMatcher("/"),
                                new AntPathRequestMatcher("/index.html"),
                                new AntPathRequestMatcher("/favicon.ico"),
                                new AntPathRequestMatcher("/**/*.js"),
                                new AntPathRequestMatcher("/**/*.css"),
                                new AntPathRequestMatcher("/**/*.png"),
                                new AntPathRequestMatcher("/**/*.jpg"),
                                new AntPathRequestMatcher("/**/*.svg"),
                                new AntPathRequestMatcher("/assets/**")
                        ).permitAll()

                        // 2. Rutas de navegación de Angular (el SpaController que creamos)
                        .requestMatchers("/{path:[^\\.]*}").permitAll()
                        //.requestMatchers("/api/product-catalog").hasRole("ADMIN")
                        .requestMatchers("/api/categories/**").hasRole("ADMIN")
                        .requestMatchers("/api/unitary/products/**").hasRole("ADMIN")
                        .requestMatchers("/api/suppliers/**").hasRole("ADMIN")
                        // Tanto ADMIN como USER pueden hacer peticiones GET (leer la lista)
                        .requestMatchers(HttpMethod.GET, "/api/stocks/**").hasAnyRole("ADMIN", "USER")
                        // Cualquier otra petición a /stocks (POST, PUT, DELETE) solo puede hacerla el ADMIN
                        .requestMatchers("/api/stocks/**").hasRole("ADMIN")
                        .requestMatchers("/api/shopping/**").hasRole("ADMIN")
                        .requestMatchers("/api/customers/**").hasRole("ADMIN")
                        .requestMatchers("/api/sales/**").hasAnyRole("ADMIN", "USER")
                        .requestMatchers("/api/reports/**").hasRole("ADMIN")

                        .requestMatchers("/api/auth/register").hasRole("ADMIN")
                        .requestMatchers("/api/auth/logout").authenticated()

                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/auth/login", "/api/auth/status", "/api/auth/verify-email", "/api/auth/resend-verification").permitAll()

                        // 4. Todo lo demás requiere estar autenticado
                        .anyRequest().authenticated()
                )
                // 2. Agregamos el filtro JWT
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // 3. AQUÍ IMPLEMENTAMOS EL PASO 4 (Reemplaza a tu antiguo CorsConfig.java)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // 1. Define el origen exacto de tu Angular (sin barra final)
        configuration.setAllowedOrigins(allowedOrigins);

        // REGLA DE ORO PARA LAS COOKIES: allowCredentials en true
        configuration.setAllowCredentials(true);

        // 2. Permite los métodos que usas
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // 3. Permite los encabezados comunes
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}