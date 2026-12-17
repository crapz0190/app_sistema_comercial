package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.productoPromocionalDtos.ProductoPromocionalRequestDTO;
import com.appcomercial.comercial.dtos.productoPromocionalDtos.ProductoPromocionalResponseDTO;
import com.appcomercial.comercial.services.ProductoPromocionalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/promotional/products")
@RequiredArgsConstructor
public class ProductoPromocionalController {

    private final ProductoPromocionalService productoPromocionalService;

    @GetMapping("/active-list")
    public ResponseEntity<List<ProductoPromocionalResponseDTO>> listar() {
        // Obtenemos todos los activos de una vez
        return ResponseEntity.ok(productoPromocionalService.listarActivos());
    }

    // Dentro de ProductoController.java
    @GetMapping("/inactive-list")
    public ResponseEntity<List<ProductoPromocionalResponseDTO>> listarInactivos() {
        //return ResponseEntity.ok(productoPromocionalService.listarTodosLosInactivos());
        return ResponseEntity.ok(productoPromocionalService.listarInactivos());
    }

    @PostMapping("/create")
    public ResponseEntity<ProductoPromocionalResponseDTO> crear(@Valid @RequestBody ProductoPromocionalRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoPromocionalService.guardar(dto));
    }

    // NUEVO ENDPOINT: GET http://localhost:8080/api/promotional/products/search-barcode?code=901
    @GetMapping("/search-barcode")
    public ResponseEntity<ProductoPromocionalResponseDTO> buscarPorCodigo(@RequestParam String codigo) {
        return ResponseEntity.ok(productoPromocionalService.buscarPorCodigo(codigo));
    }
}
