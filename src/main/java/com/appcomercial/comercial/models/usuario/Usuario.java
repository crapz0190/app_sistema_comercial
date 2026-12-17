package com.appcomercial.comercial.models.usuario;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "usuarios", uniqueConstraints = {
        @UniqueConstraint(columnNames = "username"),
        @UniqueConstraint(columnNames = "email")
})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 4, max = 50, message = "El usuario debe tener entre 4 y 50 caracteres")
    @Column(nullable = false, length = 50)
    private String username;

    @Email(message = "El email debe tener un formato válido")
    @NotBlank(message = "El email es obligatorio")
    @Column(nullable = false)
    private String email;

    // La contraseña guardada aquí SIEMPRE debe estar hasheada (BCrypt)
    @NotBlank(message = "La contraseña es obligatoria")
    @Column(nullable = false, length = 60)
    private String password;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_roles", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "rol")
    private Set<String> roles = new HashSet<>();

    @NotNull
    @Column(nullable = false)
    private Boolean activo = true;

    /**
     * Constructor para registro de usuario.
     * Validaciones básicas al crear la instancia.
     */
    public Usuario(String username, String email, String password) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username no puede estar vacío");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Email inválido");
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("La contraseña no puede estar vacía");

        this.username = username;
        this.email = email;
        this.password = password;
    }

    // --- MÉTODOS DE NEGOCIO (Evita el uso de Setters) ---

    public void actualizarPassword(String passwordHasheado) {
        if (passwordHasheado == null || passwordHasheado.isBlank()) {
            throw new IllegalArgumentException("La nueva contraseña no puede ser vacía");
        }
        this.password = passwordHasheado;
    }

    public void activar() {
        this.activo = true;
    }

    public void desactivar() {
        this.activo = false;
    }

    public void agregarRol(String rol) {
        this.roles.add(rol.toUpperCase());
    }

    public void removerRol(String rol) {
        this.roles.remove(rol.toUpperCase());
    }
}