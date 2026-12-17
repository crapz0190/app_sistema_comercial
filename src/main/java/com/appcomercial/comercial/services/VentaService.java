package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.ventaDtos.*;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.models.catalogo.ProductoPromocional;
import com.appcomercial.comercial.models.clientes.Cliente;
import com.appcomercial.comercial.models.movimientos.TipoMovimiento;
import com.appcomercial.comercial.models.ventas.DetalleVenta;
import com.appcomercial.comercial.models.ventas.MetodoPago;
import com.appcomercial.comercial.models.ventas.TipoVenta;
import com.appcomercial.comercial.models.ventas.Venta;
import com.appcomercial.comercial.repositories.ClienteRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import com.appcomercial.comercial.repositories.VentaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VentaService {
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final StockService stockService;
    private final ClienteRepository clienteRepository;
    private final ClienteService clienteService;
    private final EmailService emailService;
    private final TemplateEngine templateEngine;

    @Transactional
    public VentaResponseDTO registrarVenta(VentaRequestDTO dto) {
        // 1. Determinar el contexto de la venta
        MetodoPago medioPago = MetodoPago.valueOf(dto.medioPago().toUpperCase());

        // --- LÓGICA MODIFICADA ---
        // Determinamos qué metodo de pago usar para obtener el precio
        MetodoPago metodoParaCalculoPrecio = medioPago;

        if (medioPago == MetodoPago.CUENTA_CORRIENTE && dto.subTipoPrecio() != null) {
            // Si es cuenta corriente y el usuario eligió un precio, lo usamos para el cálculo
            metodoParaCalculoPrecio = MetodoPago.valueOf(dto.subTipoPrecio().toUpperCase());
        }
        // -------------------------

        TipoVenta tipoVenta = (medioPago == MetodoPago.CUENTA_CORRIENTE) ? TipoVenta.CUENTA_CORRIENTE : TipoVenta.CONTADO;

        // Si es cuenta corriente, buscamos al cliente primero (necesario para el constructor)
        Cliente cliente = (tipoVenta == TipoVenta.CUENTA_CORRIENTE) ? buscarCliente(dto.clienteDni()) : null;

        // 2. Instanciar Venta con el constructor protegido/público de dominio
        Venta venta = new Venta(tipoVenta, medioPago, cliente);

        // 3. Procesar items y poblar venta
        for (ItemVentaRequestDTO item : dto.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + item.productoId()));

            descontarStock(producto, item);

            // Crear detalle usando el constructor de dominio (cálculos automáticos)
            DetalleVenta detalle = new DetalleVenta(
                    producto,
                    item.cantidad(),
                    obtenerPrecioSegunMedioPago(producto, metodoParaCalculoPrecio),
                    producto.getPorcentajeIva()
            );

            venta.agregarDetalle(detalle); // Sincroniza la relación y calcula totales
        }

        // 4. Lógica de Cuenta Corriente (si aplica)
        if (tipoVenta == TipoVenta.CUENTA_CORRIENTE) {
            cliente = clienteService.procesarMovimiento(cliente.getDni(), venta.getTotal(), TipoMovimiento.VENTA);
        }

        Venta ventaGuardada = ventaRepository.save(venta);

        // 5. Notificación (Asíncrona)
        if (tipoVenta == TipoVenta.CUENTA_CORRIENTE && cliente.getEmail() != null) {
            enviarComprobanteDigital(ventaGuardada, cliente);
        }

        return convertirADTO(ventaGuardada);
    }

    private void descontarStock(Producto producto, ItemVentaRequestDTO item) {
        if (producto instanceof ProductoPromocional promo) {
            promo.getProductosIncluidos().forEach(detalle ->
                    stockService.egresar(detalle.getProductoAsociado().getId(), detalle.getCantidadIncluida().multiply(item.cantidad()))
            );
        } else {
            stockService.egresar(producto.getId(), item.cantidad());
        }
    }

    private Cliente buscarCliente(String dni) {
        if (dni == null || dni.isBlank())
            throw new BusinessRuleException("El DNI es obligatorio para Cuenta Corriente.");
        Cliente cliente = clienteRepository.findByDni(dni.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con DNI: " + dni));

        if (!cliente.isFiadoHabilitado())
            throw new BusinessRuleException("Cuenta suspendida para: " + cliente.getNombre());
        return cliente;
    }

    private void enviarComprobanteDigital(Venta venta, Cliente cliente) {
        try {
            Context context = new Context();
            context.setVariable("fecha", venta.getFechaHora());
            context.setVariable("detalles", venta.getDetalles());
            context.setVariable("total", venta.getTotal());
            context.setVariable("saludo", calcularSaludo(cliente.getNombre()));

            context.setVariable("saldoDeuda", cliente.getSaldoDeuda());
            context.setVariable("saldoFavor", cliente.getSaldoAFavor());

            emailService.enviarEmailConTemplate(cliente.getEmail(), "Detalle de compra", "email-compra", context);
        } catch (Exception e) {
            log.error("Error al preparar el envío del comprobante para {}: {}", cliente.getEmail(), e.getMessage());
        }
    }

    private String calcularSaludo(String nombre) {
        int hora = java.time.LocalTime.now().getHour();
        String momento = (hora >= 5 && hora < 12) ? "buenos días" : (hora >= 12 && hora < 20) ? "buenas tardes" : "buenas noches";
        return "Hola, " + momento + ", " + nombre;
    }

    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarTodas() {
        return ventaRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarVentasPorCliente(String dni) {
        return ventaRepository.findByClienteDni(dni.trim()).stream()
                .map(this::convertirADTO)
                .toList();
    }

    public BigDecimal obtenerPrecioSegunMedioPago(Producto producto, MetodoPago medioPago) {
        return switch (medioPago) {
            case EFECTIVO, TRANSFERENCIA, CUENTA_CORRIENTE -> producto.getPrecioEfectivo();
            case TARJETA_DEBITO -> producto.getPrecioDebito();
            case TARJETA_CREDITO -> producto.getPrecioCredito();
        };
    }

    @Transactional(readOnly = true)
    public List<VentaResponseDTO> listarPorRangoFecha(LocalDateTime inicio, LocalDateTime fin) {
        return ventaRepository.findByFechaHoraBetween(inicio, fin).stream()
                .map(this::convertirADTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoTopVentasDTO> obtenerTopProductosPorMes(int mes, int anio) {
        // 1. Calcular el primer y último instante del mes solicitado
        YearMonth anioMes = YearMonth.of(anio, mes);
        LocalDateTime inicio = anioMes.atDay(1).atStartOfDay(); // Día 1 a las 00:00:00
        LocalDateTime fin = anioMes.atEndOfMonth().atTime(23, 59, 59, 999999999); // Último día a las 23:59:59

        // 2. Ejecutar la consulta en la base de datos
        List<Object[]> resultados = ventaRepository.findTopProductosVendidosBetweenDates(inicio, fin);

        // 3. Mapear el resultado crudo (Object[]) a nuestro DTO
        return resultados.stream()
                .map(obj -> new ProductoTopVentasDTO(
                        (UUID) obj[0],        // id del producto
                        (String) obj[1],      // nombre del producto
                        (BigDecimal) obj[2]   // cantidad total vendida
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public VentaResponseDTO buscarPorId(UUID id) {
        return ventaRepository.findById(id)
                .map(this::convertirADTO)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada con ID: " + id));
    }

    private VentaResponseDTO convertirADTO(Venta v) {
        List<DetalleVentaResponseDTO> detallesDTO = v.getDetalles().stream()
                .map(d -> new DetalleVentaResponseDTO(
                        d.getId(),
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioUnitarioFacturado(),
                        d.getPorcentajeIva(),
                        d.getMontoIva(),
                        d.getSubtotalNeto(),
                        d.getTotal()
                )).toList();

        // Evita NullPointerException si el cliente es nulo (Consumidor Final)
        UUID clienteId = v.getCliente() != null ? v.getCliente().getId() : null;
        String clienteNombre = v.getCliente() != null ? v.getCliente().getNombre() : "CONSUMIDOR FINAL";

        return new VentaResponseDTO(
                v.getId(),
                v.getFechaHora(),
                v.getTipoVenta().toString(),
                v.getMedioPago().toString(),
                v.getSubtotalNeto(),
                v.getTotalIva(),
                v.getTotal(),
                clienteId,
                clienteNombre,
                detallesDTO
        );
    }
}