package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.usuario.TokenVerificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TokenVerificacionRepository extends JpaRepository<TokenVerificacion, UUID> {
    Optional<TokenVerificacion> findByTokenAndTipo(String token, TokenVerificacion.TipoToken tipo);

    // Este metodo te permite borrar todos los tokens previos
    // cuando un usuario solicita uno nuevo, evitando acumulación.
    void deleteByUsuarioId(UUID usuarioId);
}