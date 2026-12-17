package com.appcomercial.comercial.config;

import com.appcomercial.comercial.services.TokenBlacklistService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.util.StringUtils;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Extraer el token JWT del encabezado Authorization de la petición HTTP
        String token = extraerJwtDePeticion(request);

        // 2. Si el token existe y es válido, autenticamos al usuario
        if (StringUtils.hasText(token) && jwtUtils.validarToken(token) && !tokenBlacklistService.isBlacklisted(token)) {

            // Extraemos el username que viaja dentro del token
            String username = jwtUtils.getUsernameFromToken(token);

            // Cargamos los detalles del usuario desde nuestra base de datos
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // Creamos el objeto de autenticación que entiende Spring Security con sus roles correspondientes
            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Seteamos al usuario en el contexto de seguridad. A partir de acá, está "logueado" para esta petición
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 3. Continuar con el flujo normal de la petición hacia el controlador
        filterChain.doFilter(request, response);
    }

    // Metodo utilitario para sacar el token desde la Cookie HttpOnly
    private String extraerJwtDePeticion(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}
