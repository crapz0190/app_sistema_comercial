package com.appcomercial.comercial.dtos.stockDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record StockResponseDTO(
        UUID id,
        UUID productoId,
        String productoNombre,
        BigDecimal precioCosto,
        BigDecimal precioEfectivo,
        BigDecimal cantidadActual,
        BigDecimal stockMinimo,
        BigDecimal stockMaximo,
        boolean necesitaReposicion
) {
}
