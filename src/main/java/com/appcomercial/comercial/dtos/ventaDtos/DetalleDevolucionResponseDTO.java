package com.appcomercial.comercial.dtos.ventaDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleDevolucionResponseDTO(
        UUID id,
        UUID productoId,
        String productoNombre,
        BigDecimal cantidad,
        BigDecimal precioUnitarioDevuelto,
        BigDecimal porcentajeIva,
        BigDecimal montoIva,
        BigDecimal subtotalNeto,
        BigDecimal subtotal
) {
}
