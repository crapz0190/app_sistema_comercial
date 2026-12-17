package com.appcomercial.comercial.dtos.compraDtos;

import com.appcomercial.comercial.models.compras.TipoFactura;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CompraRequestDTO(
        @NotNull(message = "El proveedor es obligatorio")
        UUID proveedorId,

        @NotNull(message = "El tipo de factura es obligatorio") // 🚀 NUEVO: Validación obligatoria
        // Pueden venir nulos desde el front si la factura no los tiene
        TipoFactura tipoFactura,
        BigDecimal impuestoInterno,
        BigDecimal percepcionIibb,
        BigDecimal percepcionIva,

        @NotEmpty(message = "La compra debe tener al menos un ítem de detalle")
        List<DetalleCompraRequestDTO> detalles
) {
}
