package com.appcomercial.comercial.dtos.productoGeneralDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoBaseResponseDTO(
        UUID id,
        String nombre,
        BigDecimal precioCosto,
        BigDecimal precioEfectivo,
        BigDecimal porcentajeRecargoCredito,
        BigDecimal porcentajeRecargoDebito,
        BigDecimal precioCredito,
        BigDecimal precioDebito,
        BigDecimal porcentajeIva,
        UUID categoriaId,
        String categoriaNombre,
        String codigoBarras,
        boolean estaActivo,
        boolean isPesable
) {
}
