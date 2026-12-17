package com.appcomercial.comercial.dtos.ventaDtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record VentaResponseDTO(
        UUID id,
        LocalDateTime fechaHora,
        String tipoVenta,
        String medioPago,
        BigDecimal subtotalNeto,
        BigDecimal totalIva,
        BigDecimal total,
        UUID clienteId,
        String clienteNombreCompleto,
        List<DetalleVentaResponseDTO> detalles
) {
}
