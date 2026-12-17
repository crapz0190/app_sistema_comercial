package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.config.JwtUtils;
import com.appcomercial.comercial.dtos.usuarioDtos.*;
import com.appcomercial.comercial.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;

    // 1. Registro: Solo accesible por ADMIN (según SecurityConfig)
    @PostMapping("/register")
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequestDTO dto) {
        authService.registrarUsuario(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Usuario registrado exitosamente"));
    }

    // 2. Login: Emite la cookie JWT
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto, HttpServletResponse response) {
        JwtResponseDTO jwtResponse = authService.login(dto);

        // Agregamos la cookie de forma segura
        response.addHeader(HttpHeaders.SET_COOKIE, jwtUtils.generarCookieJwt(jwtResponse.token()).toString());

        return ResponseEntity.ok(jwtResponse);
    }

    // 3. Logout: Limpia la cookie del navegador
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request, HttpServletResponse response) {
        authService.logout(request);

        // Limpiamos la cookie seteando una vacía con maxAge = 0
        response.addHeader(HttpHeaders.SET_COOKIE, jwtUtils.limpiarCookieJwt().toString());

        return ResponseEntity.noContent().build();
    }

    // 4. Status: Verifica si la sesión es válida (Público, útil para cargar el perfil inicial)
    @GetMapping("/status")
    public ResponseEntity<UserStatusDTO> status(Authentication auth) {
        UserStatusDTO status = authService.getStatus(auth);
        return ResponseEntity.ok(status);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verificarEmail(@RequestParam String token) {
        authService.verificarEmail(token);
        return ResponseEntity.ok(Map.of("message", "Tu cuenta ha sido activada exitosamente. Ya puedes iniciar sesión."));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<?> reenviarVerificacion(@Valid @RequestBody EmailRequestDTO dto) {
        authService.reenviarEmailVerificacion(dto.email());
        // Mensaje genérico para proteger la privacidad del usuario
        return ResponseEntity.ok(Map.of("message", "Si el correo está registrado y pendiente de verificación, recibirás un nuevo enlace en breve."));
    }

    @PostMapping("/request-reset-password")
    public ResponseEntity<?> solicitarResetPassword(@RequestParam String email) {
        authService.solicitarResetPassword(email);
        return ResponseEntity.ok(Map.of("message", "Validado el correo, se enviarán las instrucciones para cambiar la contraseña."));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody PasswordResetDTO dto) {
        authService.cambiarPasswordConToken(dto.token(), dto.nuevaPassword());
        return ResponseEntity.ok(Map.of("message", "Contraseña actualizada exitosamente."));
    }
}
