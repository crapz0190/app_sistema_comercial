package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    // Busca por uno o por otro
    @Query("SELECT u FROM Usuario u WHERE u.username = :identifier OR u.email = :identifier")
    Optional<Usuario> findByUsernameOrEmail(@Param("identifier") String identifier);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Útil para el flujo de "Recuperar contraseña" donde ya sabes que es un email
    Optional<Usuario> findByEmail(String email);

    // Útil para operaciones de administración o búsqueda específica
    Optional<Usuario> findByUsername(String username);
}
