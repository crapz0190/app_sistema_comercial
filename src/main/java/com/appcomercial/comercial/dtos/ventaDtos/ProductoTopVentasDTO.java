package com.appcomercial.comercial.dtos.ventaDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoTopVentasDTO (
        UUID productoId,
        String nombreProducto,
        BigDecimal cantidadVendida
) {
}
