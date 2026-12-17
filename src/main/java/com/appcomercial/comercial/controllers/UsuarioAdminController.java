package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.models.usuario.Usuario;
import com.appcomercial.comercial.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // Solo administradores
public class UsuarioAdminController {

    private final UsuarioRepository usuarioRepository;

    @PutMapping("/{id}/status")
    public ResponseEntity<String> cambiarEstado(@PathVariable UUID id, @RequestParam boolean activar) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();

        if (activar) {
            usuario.activar();
        } else {
            usuario.desactivar();
        }

        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Estado del usuario actualizado a: " + (activar ? "Activo" : "Inactivo"));
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<String> gestionarRol(@PathVariable UUID id, @RequestParam String rol, @RequestParam boolean agregar) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();

        if (agregar) {
            usuario.agregarRol(rol);
        } else {
            usuario.removerRol(rol);
        }

        usuarioRepository.save(usuario);
        return ResponseEntity.ok("Roles actualizados exitosamente.");
    }
}