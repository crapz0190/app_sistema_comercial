package com.appcomercial.comercial.models.usuario;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Table(name = "tokens_verificacion")
public class TokenVerificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime fechaExpiracion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoToken tipo;

    @Column(nullable = false)
    private boolean utilizado = false; // Valor por defecto

    public enum TipoToken {
        VERIFICACION_EMAIL, RESET_PASSWORD
    }

    public TokenVerificacion(String token, Usuario usuario, TipoToken tipo, int expiracionEnMinutos) {
        this.token = token;
        this.usuario = usuario;
        this.tipo = tipo;
        this.fechaExpiracion = LocalDateTime.now().plusMinutes(expiracionEnMinutos);
    }

    public boolean estaExpirado() {
        return LocalDateTime.now().isAfter(this.fechaExpiracion);
    }

    public void setUtilizado(boolean utilizado) {
        this.utilizado = utilizado;
    }
}