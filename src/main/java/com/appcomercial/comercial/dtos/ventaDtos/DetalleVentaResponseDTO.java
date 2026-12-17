package com.appcomercial.comercial.dtos.ventaDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleVentaResponseDTO(
        UUID id,
        UUID productoId,
        String productoNombre,
        BigDecimal cantidad,
        BigDecimal precioUnitarioFacturado,
        BigDecimal porcentajeIva,
        BigDecimal montoIva,
        BigDecimal subtotalNeto,
        BigDecimal total
) {
}
