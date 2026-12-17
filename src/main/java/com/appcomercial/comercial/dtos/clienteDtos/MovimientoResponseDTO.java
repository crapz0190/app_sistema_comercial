package com.appcomercial.comercial.dtos.clienteDtos;

import com.appcomercial.comercial.models.movimientos.MovimientoCuenta;
import com.appcomercial.comercial.models.movimientos.TipoMovimiento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MovimientoResponseDTO(
        UUID id,
        LocalDateTime fecha,
        BigDecimal monto,
        TipoMovimiento tipo,
        UUID clienteId
) {
    public static MovimientoResponseDTO fromEntity(MovimientoCuenta m) {
        return new MovimientoResponseDTO(m.getId(), m.getFecha(), m.getMonto(), m.getTipo(), m.getCliente().getId());
    }
}