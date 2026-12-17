package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.proveedorDtos.ProveedorRequestDTO;
import com.appcomercial.comercial.dtos.proveedorDtos.ProveedorResponseDTO;
import com.appcomercial.comercial.dtos.proveedorDtos.ProveedorUpdateRequestDTO;
import com.appcomercial.comercial.services.ProveedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID; // 👈 Importado

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/suppliers")
public class ProveedorController {
    private final ProveedorService proveedorService;

    @GetMapping("/active")
    public ResponseEntity<List<ProveedorResponseDTO>> listarActivos() {
        return ResponseEntity.ok(proveedorService.listarActivos());
    }

    @GetMapping("/inactive")
    public ResponseEntity<List<ProveedorResponseDTO>> listarInactivos() {
        return ResponseEntity.ok(proveedorService.listarInactivos());
    }

    @PostMapping("/create")
    public ResponseEntity<ProveedorResponseDTO> crear(@Valid @RequestBody ProveedorRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proveedorService.guardar(dto));
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<ProveedorResponseDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ProveedorUpdateRequestDTO dto) {
        return ResponseEntity.ok(proveedorService.modificar(id, dto));
    }

    @DeleteMapping("/{id}/disable")
    public ResponseEntity<Void> inhabilitar(@PathVariable UUID id) {
        proveedorService.inhabilitarEstado(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<ProveedorResponseDTO> habilitar(
            @PathVariable UUID id,
            @RequestParam Boolean activo) {

        return ResponseEntity.ok(proveedorService.habilitarEstado(id, activo));
    }
}