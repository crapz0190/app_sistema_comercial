package com.appcomercial.comercial.dtos.reporteFiscalDtos;

import java.math.BigDecimal;

// DTO para el Dueño (Análisis financiero)
public record ReporteFinancieroResponseDTO(
        BigDecimal totalGeneral,
        BigDecimal totalEfectivo,
        BigDecimal totalDebito,
        BigDecimal totalCredito,
        BigDecimal totalTransferencia,
        BigDecimal totalCuentaCorriente
) {
}
