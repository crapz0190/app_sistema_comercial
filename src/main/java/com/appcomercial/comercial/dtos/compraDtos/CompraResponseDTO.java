package com.appcomercial.comercial.dtos.compraDtos;

import com.appcomercial.comercial.models.compras.EstadoCompra;
import com.appcomercial.comercial.models.compras.TipoFactura;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record CompraResponseDTO(
        UUID id,
        LocalDateTime fechaHora,
        TipoFactura tipoFactura,
        EstadoCompra estado, // Para que el Front sepa si está PENDIENTE o CONSOLIDADA
        BigDecimal subtotalNeto, // Total sin impuestos
        BigDecimal totalIva,     // Total de impuestos acumulados
        BigDecimal impuestoInterno,
        BigDecimal percepcionIibb,
        BigDecimal percepcionIva,
        BigDecimal total,  // Total final de la factura (incluye todos los impuestos)
        UUID proveedorId,
        String proveedorRazonSocial,
        List<DetalleCompraResponseDTO> detalles
) {
}
