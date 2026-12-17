package com.appcomercial.comercial.dtos.clienteDtos;

import com.appcomercial.comercial.models.clientes.Cliente;
import java.math.BigDecimal;
import java.util.UUID;

public record ClienteResponseDTO(
        UUID id,
        String dni,
        String nombre,
        String apellido,
        String nombreCompleto,
        String email,
        BigDecimal limiteCredito,
        BigDecimal saldoDeuda,
        BigDecimal saldoAFavor,
        boolean fiadoHabilitado
) {
    // Aquí es exactamente donde debe ir el metodo:
    public static ClienteResponseDTO fromEntity(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getDni(),
                cliente.getNombre(),
                cliente.getApellido(),
                cliente.getApellido() + ", " + cliente.getNombre(),
                cliente.getEmail(),
                cliente.getLimiteCredito(),
                cliente.getSaldoDeuda(),
                cliente.getSaldoAFavor(),
                cliente.isFiadoHabilitado()
        );
    }
}