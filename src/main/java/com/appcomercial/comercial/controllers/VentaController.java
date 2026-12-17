package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.ventaDtos.*;
import com.appcomercial.comercial.services.DevolucionService;
import com.appcomercial.comercial.services.VentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID; // 👈 Importado

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sales")
public class VentaController {
    private final VentaService ventaService;
    private final DevolucionService devolucionService;

    @PostMapping("/create")
    public ResponseEntity<VentaResponseDTO> crear(@Valid @RequestBody VentaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrarVenta(dto));
    }

    @GetMapping("/list")
    public ResponseEntity<List<VentaResponseDTO>> listar() {
        return ResponseEntity.ok(ventaService.listarTodas());
    }

    @PostMapping("/{id}/process-return")
    public ResponseEntity<DevolucionResponseDTO> devolucion(
            @PathVariable UUID id,
            @Valid @RequestBody DevolucionRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(devolucionService.procesarDevolucion(id, dto));
    }

    @GetMapping("/customer/{dni}/sales-list")
    public ResponseEntity<List<VentaResponseDTO>> listarVentasPorCliente(@PathVariable String dni) {
        return ResponseEntity.ok(ventaService.listarVentasPorCliente(dni));
    }

    // 1. Obtener una venta por su ID (Para ver el ticket detallado)
    @GetMapping("/{id}/sale")
    public ResponseEntity<VentaResponseDTO> obtenerPorId(@PathVariable UUID id) {
        return ResponseEntity.ok(ventaService.buscarPorId(id));
    }

    // 2. Obtener todas las devoluciones de una venta específica
    @GetMapping("/{id}/returns-list")
    public ResponseEntity<List<DevolucionResponseDTO>> listarDevolucionesPorVenta(@PathVariable UUID id) {
        return ResponseEntity.ok(devolucionService.listarPorVenta(id));
    }

    // 3. Filtrar ventas por rango de fechas (Muy necesario para cierres de caja)
    @GetMapping("/sales-filter")
    public ResponseEntity<List<VentaResponseDTO>> listarPorFecha(@Valid FiltroRangoFechaDTO filtro) {
        return ResponseEntity.ok(ventaService.listarPorRangoFecha(filtro.inicio(), filtro.fin()));
    }

    // 4. Obtener el ranking de productos más vendidos por mes
    @GetMapping("/top-products")
    public ResponseEntity<List<ProductoTopVentasDTO>> obtenerTopProductosDelMes(@Valid FiltroMesAnioDTO filtro) {

        return ResponseEntity.ok(ventaService.obtenerTopProductosPorMes(filtro.mes(), filtro.anio()));
    }
}