package com.appcomercial.comercial.config;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;

@Component
public class JwtUtils {
    // Injectamos la clave secreta desde el archivo application.properties
    @Value("${app.security.jwt.secret}")
    private String jwtSecret;

    // Injectamos el tiempo de expiración (24 horas) de forma numérica
    @Value("${app.security.jwt.expiration-ms}")
    private long jwtExpirationMs;

    // Convertimos el String inyectado en un objeto SecretKey seguro
    private SecretKey getSigningKey() {
        byte[] keyBytes = this.jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // 1. Metodo para GENERAR el Token JWT
    public String generarToken(String username, Set<String> roles) {
        Date ahora = new Date();
        Date fechaExpiracion = new Date(ahora.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(username)                 // Seteamos el usuario como el "subject" del token
                .claim("roles", roles)             // Almacenamos los roles dentro de los claims públicos del token
                .issuedAt(ahora)                   // Fecha de emisión
                .expiration(fechaExpiracion)       // Fecha de vencimiento configurada
                .signWith(getSigningKey())         // Firmamos el token digitalmente usando la llave secreta
                .compact();                        // Construye el String final comprimido del token
    }

    // 2. Metodo para extraer el Username de adentro de un Token
    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // 3. Metodo para VALIDAR que el Token sea auténtico, no esté expirado ni alterado
    public boolean validarToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true; // Si el parseo tiene éxito, el token es legítimo y vigente
        } catch (JwtException | IllegalArgumentException e) {
            // Captura errores si la firma expiró, cambió un caracter o es inválida
            return false;
        }
    }

    // Generar la cookie con el token
    public ResponseCookie generarCookieJwt(String jwt) {
        return ResponseCookie.from("jwt", jwt)
                .httpOnly(true)
                .secure(false) // PONER EN TRUE EN PRODUCCIÓN (HTTPS)
                .path("/")
                .maxAge(jwtExpirationMs / 1000) // 1 día
                .sameSite("Lax")
                .build();
    }

    // Generar una cookie vacía para borrar la sesión
    public ResponseCookie limpiarCookieJwt() {
        return ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0) // 0 elimina la cookie
                .sameSite("Lax")
                .build();
    }

}
