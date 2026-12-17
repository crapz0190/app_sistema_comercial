package com.appcomercial.comercial.dtos.ventaDtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record VentaRequestDTO(
        @Pattern(regexp = "CONTADO|CUENTA_CORRIENTE", message = "tipoVenta debe ser CONTADO o CUENTA_CORRIENTE")
        String tipoVenta, // "CONTADO" o "CUENTA_CORRIENTE"
        // MODIFICADO: Regex actualizada con los nuevos valores del Enum comercial
        @Pattern(regexp = "EFECTIVO|TARJETA_DEBITO|TARJETA_CREDITO|TRANSFERENCIA|CUENTA_CORRIENTE",
                message = "medioPago debe ser EFECTIVO, TARJETA_DEBITO, TARJETA_CREDITO, TRANSFERENCIA o CUENTA_CORRIENTE")
        String medioPago,
        String clienteDni,
        @NotEmpty(message = "La venta debe contener al menos un producto")
        @Valid // Crucial para que Spring también valide cada ítem de la lista
        List<ItemVentaRequestDTO> items,
        String subTipoPrecio
) {
}
