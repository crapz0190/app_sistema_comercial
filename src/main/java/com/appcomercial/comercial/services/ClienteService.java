package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.clienteDtos.ClienteRequestDTO;
import com.appcomercial.comercial.dtos.clienteDtos.ClienteResponseDTO;
import com.appcomercial.comercial.dtos.clienteDtos.MovimientoResponseDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ConflictException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.clientes.Cliente;
import com.appcomercial.comercial.models.movimientos.MovimientoCuenta;
import com.appcomercial.comercial.models.movimientos.TipoMovimiento;
import com.appcomercial.comercial.repositories.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarFiadoresHabilitados() {
        return clienteRepository.findByFiadoHabilitadoTrue().stream()
                .map(ClienteResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarFiadoresInhabilitados() {
        return clienteRepository.findByFiadoHabilitadoFalse().stream()
                .map(ClienteResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorDni(String dni) {
        return clienteRepository.findByDni(dni)
                .map(ClienteResponseDTO::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con DNI: " + dni));
    }

    @Transactional
    public ClienteResponseDTO crearCliente(ClienteRequestDTO dto) {
        // 1. SUGERENCIA: Validación de duplicados antes de crear
        if (clienteRepository.existsByDni(dto.dni())) {
            throw new ConflictException("Ya existe un cliente registrado con el DNI: " + dto.dni());
        }

        Cliente cliente = new Cliente(
                dto.dni().trim(),
                dto.nombre().trim(),
                dto.apellido().trim(),
                dto.email().trim(),
                dto.limiteCredito(),
                dto.fiadoHabilitado()
        );

        return ClienteResponseDTO.fromEntity(clienteRepository.save(cliente));
    }

    /**
     * Ahora registrarPago es simplemente un alias de procesarMovimiento
     * con el tipo PAGO. Esto asegura que el historial se guarde siempre.
     */
    @Transactional
    public ClienteResponseDTO registrarPago(String dni, BigDecimal monto) {
        Cliente cliente = procesarMovimiento(dni, monto, TipoMovimiento.PAGO);
        return ClienteResponseDTO.fromEntity(cliente);
    }

    @Transactional
    public Cliente procesarMovimiento(String dni, BigDecimal monto, TipoMovimiento tipo) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("El monto debe ser mayor a cero.");
        }

        Cliente cliente = clienteRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con DNI: " + dni));

        // 1. Validación de Límite
        if (tipo == TipoMovimiento.VENTA) {
            if (!cliente.isFiadoHabilitado()) {
                throw new BusinessRuleException("El cliente " + cliente.getNombre() + " no tiene habilitado el fiado.");
            }
            BigDecimal deudaEfectiva = cliente.getSaldoDeuda().subtract(cliente.getSaldoAFavor());
            if (deudaEfectiva.add(monto).compareTo(cliente.getLimiteCredito()) > 0) {
                throw new BusinessRuleException("La operación supera el límite de crédito disponible.");
            }
        }

        // 2. Creación del movimiento usando el constructor definido
        MovimientoCuenta mov = new MovimientoCuenta(cliente, monto, tipo);

        // 3. Delegación al modelo (el modelo manejará la relación bidireccional)
        cliente.agregarMovimiento(mov);

        return cliente;
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponseDTO> obtenerMovimientosPorDni(String dni) {
        Cliente cliente = clienteRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con DNI: " + dni));

        // Devolvemos la lista de movimientos del cliente
        return cliente.getMovimientos().stream()
                .map(MovimientoResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void actualizarEmail(String dni, String nuevoEmail) {
        Cliente cliente = clienteRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con DNI: " + dni));

        // Aquí podrías agregar lógica extra (validar formato de email, verificar si ya existe, etc.)
        cliente.setEmail(nuevoEmail);
    }

    @Transactional
    public ClienteResponseDTO cambiarEstado(String dni, boolean habilitado) {
        // 1. Buscamos al cliente (si no existe, saltará tu ResourceNotFoundException)
        Cliente cliente = clienteRepository.findByDni(dni)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con el DNI: " + dni));

        // 2. REGLA DE NEGOCIO: Si se intenta INHABILITAR, verificamos saldos en cero
        if (!habilitado) {
            boolean tieneDeuda = cliente.getSaldoDeuda() != null && cliente.getSaldoDeuda().compareTo(BigDecimal.ZERO) > 0;
            boolean tieneSaldoFavor = cliente.getSaldoAFavor() != null && cliente.getSaldoAFavor().compareTo(BigDecimal.ZERO) > 0;

            if (tieneDeuda || tieneSaldoFavor) {
                throw new BusinessRuleException("No se puede inhabilitar un cliente con deudas pendientes o saldos activos.");
            }
        }

        // 3. Modificamos el estado y guardamos
        cliente.setFiadoHabilitado(habilitado);
        Cliente clienteActualizado = clienteRepository.save(cliente);

        // 4. Retornamos el DTO de respuesta mapeado
        return ClienteResponseDTO.fromEntity(clienteActualizado);
    }
}