package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.reporteFiscalDtos.ReporteFinancieroResponseDTO;
import com.appcomercial.comercial.dtos.reporteFiscalDtos.ReporteFiscalResponseDTO;
import com.appcomercial.comercial.services.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    // Endpoint para AFIP / Contador
    @GetMapping("/fiscal")
    public ResponseEntity<ReporteFiscalResponseDTO> reporteFiscal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(reporteService.generarReporteFiscal(inicio, fin));
    }

    // Endpoint para el Dueño / Cierre de Caja
    @GetMapping("/financial")
    public ResponseEntity<ReporteFinancieroResponseDTO> reporteFinanciero(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(reporteService.generarReporteFinanciero(inicio, fin));
    }
}