package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseRequestDTO;
import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseResponseDTO;
import com.appcomercial.comercial.services.ProductoUnitarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/unitary/products")
@RequiredArgsConstructor
public class ProductoUnitarioController {
    private final ProductoUnitarioService productoUnitarioService;

    @GetMapping("/active-list")
    public ResponseEntity<List<ProductoBaseResponseDTO>> listarActivos() {
        return ResponseEntity.ok(productoUnitarioService.listarActivos());
    }

    @GetMapping("/inactive-list")
    public ResponseEntity<List<ProductoBaseResponseDTO>> listarInactivos() {
        return ResponseEntity.ok(productoUnitarioService.listarInactivos());
    }

    @PostMapping("/create")
    public ResponseEntity<ProductoBaseResponseDTO> crear(@Valid @RequestBody ProductoBaseRequestDTO dto) {
        ProductoBaseResponseDTO nuevoProducto = productoUnitarioService.guardar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}/update")
    public ResponseEntity<ProductoBaseResponseDTO> actualizar(
            @PathVariable UUID id,
            @Valid @RequestBody ProductoBaseRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.OK).body(productoUnitarioService.modificar(id, dto));
    }
}