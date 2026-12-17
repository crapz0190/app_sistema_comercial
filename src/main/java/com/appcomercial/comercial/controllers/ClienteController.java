package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.clienteDtos.*;
import com.appcomercial.comercial.models.clientes.Cliente;
import com.appcomercial.comercial.models.movimientos.MovimientoCuenta;
import com.appcomercial.comercial.models.movimientos.TipoMovimiento;
import com.appcomercial.comercial.services.ClienteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Validated
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping("/dni/{dni}/search")
    public ResponseEntity<ClienteResponseDTO> buscarPorDni(@PathVariable @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números") String dni) {
        return ResponseEntity.ok(clienteService.buscarPorDni(dni));
    }

    @GetMapping("/active-list")
    public ResponseEntity<List<ClienteResponseDTO>> listarConFiadoHabilitado() {
        return ResponseEntity.ok(clienteService.listarFiadoresHabilitados());
    }

    @GetMapping("/inactive-list")
    public ResponseEntity<List<ClienteResponseDTO>> listarSinFiadoHabilitado() {
        return ResponseEntity.ok(clienteService.listarFiadoresInhabilitados());
    }

    // Agrega esto en tu ClienteController
    @GetMapping("/dni/{dni}/movements")
    public ResponseEntity<List<MovimientoResponseDTO>> listarMovimientos(@PathVariable @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números") String dni) {
        // Necesitarás un metodo en ClienteService para esto
        return ResponseEntity.ok(clienteService.obtenerMovimientosPorDni(dni));
    }

    @PostMapping("/create")
    public ResponseEntity<ClienteResponseDTO> crear(@Valid @RequestBody ClienteRequestDTO dto) {
        return ResponseEntity.ok(clienteService.crearCliente(dto));
    }

    @PostMapping("/dni/{dni}/pay-debt")
    public ResponseEntity<ClienteResponseDTO> pagarDeuda(
            @PathVariable @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números") String dni,
            @Valid @RequestBody MontoRequestDTO dto) {
        return ResponseEntity.ok(clienteService.registrarPago(dni, dto.monto()));
    }

    // Agrega esto en tu ClienteController
    @PostMapping("/dni/{dni}/shopping-list")
    public ResponseEntity<ClienteResponseDTO> registrarVenta(
            @PathVariable @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números") String dni,
            @Valid @RequestBody MontoRequestDTO dto) {
        Cliente cliente = clienteService.procesarMovimiento(dni, dto.monto(), TipoMovimiento.VENTA);
        return ResponseEntity.ok(ClienteResponseDTO.fromEntity(cliente));
    }

    @PatchMapping("/dni/{dni}/update-email")
    public ResponseEntity<Void> actualizarEmail(
            @PathVariable @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números") String dni,
            @Valid @RequestBody ClienteUpdateEmailDTO dto) {

        // El @RequestBody String recibirá el email.
        // Si fuera necesario un formato JSON, podrías crear un DTO pequeño.
        clienteService.actualizarEmail(dni, dto.email());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/dni/{dni}/enablement-exchange")
    public ResponseEntity<ClienteResponseDTO> cambiarEstadoFiado(
            @PathVariable
            @Pattern(regexp = "^\\d{7,8}$", message = "El DNI debe tener entre 7 y 8 números")
            String dni,
            @RequestParam boolean enablement) {

        return ResponseEntity.ok(clienteService.cambiarEstado(dni, enablement));
    }
}