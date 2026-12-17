package com.appcomercial.comercial.dtos.compraDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record DetalleCompraResponseDTO(
        UUID id,
        UUID productoId,
        String productoNombre,
        BigDecimal cantidad,
        BigDecimal precioCosto, // Neto
        BigDecimal porcentajeIva,
        BigDecimal montoIva,    // Impuesto calculado para esta fila
        BigDecimal subtotalNeto, // cantidad * precioCosto
        BigDecimal subtotalBruto // subtotalNeto + montoIva (Con IVA incluido)
) {
}
