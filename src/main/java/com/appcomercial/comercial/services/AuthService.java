package com.appcomercial.comercial.services;

import com.appcomercial.comercial.config.JwtUtils;
import com.appcomercial.comercial.dtos.usuarioDtos.JwtResponseDTO;
import com.appcomercial.comercial.dtos.usuarioDtos.LoginRequestDTO;
import com.appcomercial.comercial.dtos.usuarioDtos.RegistroRequestDTO;
import com.appcomercial.comercial.dtos.usuarioDtos.UserStatusDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.usuario.TokenVerificacion;
import com.appcomercial.comercial.models.usuario.Usuario;
import com.appcomercial.comercial.repositories.TokenVerificacionRepository;
import com.appcomercial.comercial.repositories.UsuarioRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final TokenBlacklistService tokenBlacklistService;
    private final TokenVerificacionRepository tokenVerificacionRepository;
    private final EmailService emailService;

    @Value("${app.security.verification.url}")
    private String verificationUrl;

    @Value("${app.security.reset-password.url}")
    private String resetPasswordUrl;

    @Value("${app.security.verification.expiration-minutes}")
    private int verificationExpirationMinutes;

    @Value("${app.security.reset.expiration-minutes}")
    private int resetExpirationMinutes;

    @Transactional
    public Usuario registrarUsuario(RegistroRequestDTO request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso");
        }
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("El email ya se encuentra registrado");
        }

        Usuario nuevoUsuario = new Usuario(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password())
        );

        // 1. Desactivamos al usuario y asignamos rol
        nuevoUsuario.desactivar();
        nuevoUsuario.agregarRol("ROLE_USER");
        Usuario guardado = usuarioRepository.save(nuevoUsuario);

        // 2. Generamos token de verificación (Válido por 24 horas)
        String token = UUID.randomUUID().toString();
        TokenVerificacion tokenEntity = new TokenVerificacion(token, guardado, TokenVerificacion.TipoToken.VERIFICACION_EMAIL, verificationExpirationMinutes);
        tokenVerificacionRepository.save(tokenEntity);

        // 3. Preparamos los datos para el template
        Context context = new Context();
        context.setVariable("urlVerificacion", verificationUrl + "?token=" + token);
        context.setVariable("tiempoExpiracion", verificationExpirationMinutes);

        // 2. Delegar el envío (El Auth ya no sabe si es HTML, texto plano o PDF)
        emailService.enviarEmailConTemplate(guardado.getEmail(), "Verifica tu cuenta", "verificacion-email", context);

        return guardado;
    }

    @Transactional
    public void verificarEmail(String token) {
        TokenVerificacion tokenEntity = tokenVerificacionRepository.findByTokenAndTipo(token, TokenVerificacion.TipoToken.VERIFICACION_EMAIL)
                .orElseThrow(() -> new BusinessRuleException("Token inválido o no encontrado"));

        if (tokenEntity.isUtilizado()) {
            throw new BusinessRuleException("El token ya ha sido utilizado. Por favor inicia sesión.");
        }

        if (tokenEntity.estaExpirado()) {
            throw new BusinessRuleException("El token de verificación ha expirado. Por favor solicita uno nuevo.");
        }

        Usuario usuario = tokenEntity.getUsuario();
        usuario.activar(); // Usamos tu metodo del modelo
        usuarioRepository.save(usuario);

        // Eliminamos el token para que no se pueda reusar
        //tokenVerificacionRepository.delete(tokenEntity);
        tokenEntity.setUtilizado(true);
        tokenVerificacionRepository.save(tokenEntity);
    }

    @Transactional
    public void solicitarResetPassword(String email) {
        Usuario usuario = usuarioRepository.findByUsernameOrEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un usuario con ese correo"));

        // 1. Generamos token (usamos la configuración específica de reset)
        String token = UUID.randomUUID().toString();
        TokenVerificacion tokenEntity = new TokenVerificacion(
                token,
                usuario,
                TokenVerificacion.TipoToken.RESET_PASSWORD,
                resetExpirationMinutes
        );
        tokenVerificacionRepository.save(tokenEntity);

        // 2. Preparamos el contexto (usamos la URL específica de reset)
        Context context = new Context();
        context.setVariable("urlReset", resetPasswordUrl + "?token=" + token);
        context.setVariable("expiracion", resetExpirationMinutes);

        // 3. Enviamos usando el metodo unificado
        emailService.enviarEmailConTemplate(
                usuario.getEmail(),
                "Recuperación de contraseña",
                "reset-password",
                context
        );
    }

    @Transactional
    public void cambiarPasswordConToken(String token, String nuevaPassword) {
        TokenVerificacion tokenEntity = tokenVerificacionRepository.findByTokenAndTipo(token, TokenVerificacion.TipoToken.RESET_PASSWORD)
                .orElseThrow(() -> new BusinessRuleException("Token inválido o no encontrado"));

        if (tokenEntity.estaExpirado()) {
            throw new BusinessRuleException("El token ha expirado. Solicita un nuevo cambio de contraseña.");
        }

        Usuario usuario = tokenEntity.getUsuario();
        // Usamos tu metodo de negocio para actualizar
        usuario.actualizarPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepository.save(usuario);

        tokenVerificacionRepository.delete(tokenEntity);
    }

    @Transactional
    public void reenviarEmailVerificacion(String email) {
        // 1. Buscamos al usuario por email
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessRuleException("No se encontró usuario con ese correo"));

        // 2. Verificamos si ya está activo
        if (usuario.getActivo()) {
            throw new BusinessRuleException("Esta cuenta ya está verificada.");
        }

        // 3. Borramos cualquier token previo pendiente para este usuario
        tokenVerificacionRepository.deleteByUsuarioId(usuario.getId());

        // 4. Generamos uno nuevo
        String token = UUID.randomUUID().toString();
        TokenVerificacion nuevoToken = new TokenVerificacion(
                token,
                usuario,
                TokenVerificacion.TipoToken.VERIFICACION_EMAIL,
                1440 // Mismo tiempo que usaste al registrar
        );
        tokenVerificacionRepository.save(nuevoToken);

        // 5. Preparamos el contexto para el template
        Context context = new Context();
        context.setVariable("urlVerificacion", verificationUrl + "?token=" + token);
        context.setVariable("tiempoExpiracion", verificationExpirationMinutes);

        // 6. Enviamos usando el metodo unificado
        emailService.enviarEmailConTemplate(
                usuario.getEmail(),
                "Reenvío: Verifica tu cuenta",
                "verificacion-email",
                context
        );
    }

    public JwtResponseDTO login(LoginRequestDTO request) {
        Usuario usuario = usuarioRepository.findByUsernameOrEmail(request.identifier())
                .orElseThrow(() -> new BadCredentialsException("Credenciales incorrectas"));

        // Validación de seguridad: Cuenta activa
        if (!usuario.getActivo()) {
            throw new BadCredentialsException("La cuenta no ha sido verificada. Revisa tu correo.");
        }

        if (!passwordEncoder.matches(request.password(), usuario.getPassword())) {
            throw new BadCredentialsException("Credenciales incorrectas");
        }

        // El resto sigue igual...
        Set<String> roles = usuario.getRoles(); // Puedes obtener los roles directamente del usuario
        String token = jwtUtils.generarToken(usuario.getUsername(), roles);
        return new JwtResponseDTO(token, usuario.getUsername(), roles);
    }

    public void logout(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("jwt".equals(cookie.getName())) {
                    tokenBlacklistService.addToBlacklist(cookie.getValue());
                    break;
                }
            }
        }
    }

    public UserStatusDTO getStatus(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return new UserStatusDTO(false, null, List.of());
        }

        var roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return new UserStatusDTO(true, auth.getName(), roles);
    }
}