package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.stockDtos.CantidadRequestDTO;
import com.appcomercial.comercial.dtos.stockDtos.StockResponseDTO;
import com.appcomercial.comercial.dtos.stockDtos.StockUpdateRequestDTO;
import com.appcomercial.comercial.services.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {
    private final StockService service;

    @GetMapping("/list")
    public ResponseEntity<List<StockResponseDTO>> listarTodo() {
        return ResponseEntity.ok(service.listarTodo());
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<StockResponseDTO>> obtenerAlertas() {
        return ResponseEntity.ok(service.listarAlertas());
    }

    @PutMapping("/{productoId}/boundaries")
    public ResponseEntity<StockResponseDTO> actualizarLimites(@PathVariable UUID productoId, @Valid @RequestBody StockUpdateRequestDTO dto) {
        return ResponseEntity.ok(service.configurarLimites(productoId, dto));
    }
}