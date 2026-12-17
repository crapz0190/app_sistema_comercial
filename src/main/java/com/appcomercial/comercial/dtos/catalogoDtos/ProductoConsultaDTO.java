package com.appcomercial.comercial.dtos.catalogoDtos;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductoConsultaDTO(
        UUID id,
        String nombre,
        String codigoBarras,
        BigDecimal precioEfectivo,
        boolean esPromocional
        // Agrega aquí solo lo que quieras mostrar
) {
}
