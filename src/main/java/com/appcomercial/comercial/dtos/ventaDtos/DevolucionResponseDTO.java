package com.appcomercial.comercial.dtos.ventaDtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record DevolucionResponseDTO(
        UUID id,
        UUID ventaId,
        LocalDateTime fechaHora,
        BigDecimal subtotalNeto,
        BigDecimal totalIva,
        BigDecimal total,
        List<DetalleDevolucionResponseDTO> detalles
) {
}
