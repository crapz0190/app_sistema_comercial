package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseRequestDTO;
import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseResponseDTO;
import com.appcomercial.comercial.services.ProductoPesableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/weighable/products")
public class ProductoPesableController {
    private final ProductoPesableService productoPesableService;

    @GetMapping("/active-list")
    public ResponseEntity<List<ProductoBaseResponseDTO>> listarActivos() {
        return ResponseEntity.ok(productoPesableService.listarActivos());
    }

    @GetMapping("/inactive-list")
    public ResponseEntity<List<ProductoBaseResponseDTO>> listarInactivos() {
        return ResponseEntity.ok(productoPesableService.listarInactivos());
    }

    @PostMapping("/create")
    public ResponseEntity<ProductoBaseResponseDTO> crear(@Valid @RequestBody ProductoBaseRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoPesableService.guardar(dto));
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<ProductoBaseResponseDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ProductoBaseRequestDTO dto) {
        return ResponseEntity.ok(productoPesableService.modificar(id, dto));
    }
}
