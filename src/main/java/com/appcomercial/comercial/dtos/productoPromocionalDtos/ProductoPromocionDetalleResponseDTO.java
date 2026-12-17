package com.appcomercial.comercial.dtos.productoPromocionalDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoPromocionDetalleResponseDTO(
        UUID id,
        UUID productoAsociadoId,
        String productoAsociadoNombre,
        String tipoProductoAsociado, // Muestra si es 'UNITARIO' o 'PESABLE'
        BigDecimal cantidadIncluida
) {
}
