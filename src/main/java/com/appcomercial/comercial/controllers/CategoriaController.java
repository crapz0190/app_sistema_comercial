package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.categoriaDtos.CategoriaArbolResponseDTO;
import com.appcomercial.comercial.dtos.categoriaDtos.CategoriaRequestDTO;
import com.appcomercial.comercial.dtos.categoriaDtos.CategoriaResponseDTO;
import com.appcomercial.comercial.services.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoriaController {
    private final CategoriaService categoriaService;

    @GetMapping("/list")
    // 2. Cambiamos el tipo genérico de la lista al DTO
    public ResponseEntity<List<CategoriaArbolResponseDTO>> listar() {
        // Como el servicio ya devuelve la lista de DTOs, el "return" queda igual de limpio
        return ResponseEntity.ok(categoriaService.obtenerArbolCategorias());
    }

    @PostMapping("/create")
    public ResponseEntity<CategoriaResponseDTO> crear(@Valid @RequestBody CategoriaRequestDTO dto) {
        CategoriaResponseDTO nuevaCategoria = categoriaService.guardarCategoria(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<CategoriaResponseDTO> actualizar(@PathVariable UUID id, @Valid @RequestBody CategoriaRequestDTO dto) {
        return ResponseEntity.ok(categoriaService.modificarCategoria(id, dto));
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        categoriaService.eliminarCategoria(id);
        return ResponseEntity.noContent().build(); // Devuelve un estado 204 sin cuerpo
    }
}
