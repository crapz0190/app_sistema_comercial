package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseResponseDTO;
import com.appcomercial.comercial.services.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductoController {
    private final ProductoService productoService;

    @PatchMapping("/{id}/disable")
    public ResponseEntity<Void> inhabilitar(@PathVariable UUID id) {
        productoService.inhabilitarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<Void> habilitar(@PathVariable UUID id) {
        productoService.habilitarProducto(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search-to-load")
    public ResponseEntity<ProductoBaseResponseDTO> buscarParaCarga(@RequestParam String codigo) {
        return productoService.buscarParaAlta(codigo)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/search-barcode")
    public ResponseEntity<ProductoBaseResponseDTO> buscarPorCodigo(@RequestParam String codigo) {
        return ResponseEntity.ok(productoService.buscarPorCodigoBarras(codigo));
    }
}
