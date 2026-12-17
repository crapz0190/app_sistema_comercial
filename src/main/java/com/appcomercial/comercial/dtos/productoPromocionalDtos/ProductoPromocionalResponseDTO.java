package com.appcomercial.comercial.dtos.productoPromocionalDtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ProductoPromocionalResponseDTO(
        UUID id,
        String nombre,
        BigDecimal precioEfectivo,
        BigDecimal porcentajeRecargoCredito,
        BigDecimal porcentajeRecargoDebito,
        BigDecimal precioCredito,
        BigDecimal precioDebito,
        UUID categoriaId,
        String categoriaNombre,
        LocalDate fechaDesde,
        LocalDate fechaHasta,
        String codigoBarras,
        boolean estaActivo,
        List<ProductoPromocionDetalleResponseDTO> productosIncluidos
) {
}
