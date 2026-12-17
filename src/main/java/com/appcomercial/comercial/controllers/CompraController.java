package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.compraDtos.CompraRequestDTO;
import com.appcomercial.comercial.dtos.compraDtos.CompraResponseDTO;
import com.appcomercial.comercial.services.CompraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/shopping")
@RequiredArgsConstructor
public class CompraController {
    private final CompraService compraService;

    @PostMapping("/create")
    public ResponseEntity<CompraResponseDTO> crear(@Valid @RequestBody CompraRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(compraService.registrar(dto));
    }

    @GetMapping("/list")
    public ResponseEntity<List<CompraResponseDTO>> listar() {
        return ResponseEntity.ok(compraService.listar());
    }

    // Endpoint para modificar un remito de compra pendiente (PUT /api/compras/{id})
    @PutMapping("/{id}/update")
    public ResponseEntity<CompraResponseDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody CompraRequestDTO dto) {
        return ResponseEntity.ok(compraService.modificar(id, dto));
    }

    @PostMapping("/{id}/consolidate")
    public ResponseEntity<CompraResponseDTO> consolidar(@PathVariable UUID id) {
        return ResponseEntity.ok(compraService.consolidarCompra(id));
    }
}
