package com.appcomercial.comercial.dtos.reporteFiscalDtos;

import java.math.BigDecimal;

// DTO para el Contador (Posición IVA e IIBB)
public record ReporteFiscalResponseDTO(
        BigDecimal totalVentasNeto,
        BigDecimal totalIvaVentas,
        BigDecimal totalComprasNeto,
        BigDecimal totalIvaCompras,
        BigDecimal totalPercepcionesIva,
        BigDecimal totalPercepcionesIibb,
        BigDecimal saldoIvaTecnico // (IVA Ventas) - (IVA Compras + Percepciones IVA)
) {
}
