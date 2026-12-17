package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.ventaDtos.DetalleDevolucionResponseDTO;
import com.appcomercial.comercial.dtos.ventaDtos.DevolucionRequestDTO;
import com.appcomercial.comercial.dtos.ventaDtos.DevolucionResponseDTO;
import com.appcomercial.comercial.dtos.ventaDtos.ItemDevolucionRequestDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.models.ventas.DetalleDevolucion;
import com.appcomercial.comercial.models.ventas.DetalleVenta;
import com.appcomercial.comercial.models.ventas.Devolucion;
import com.appcomercial.comercial.models.ventas.Venta;
import com.appcomercial.comercial.repositories.DevolucionRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import com.appcomercial.comercial.repositories.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DevolucionService {

    private final DevolucionRepository devolucionRepository;
    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final StockService stockService;

    @Transactional
    public DevolucionResponseDTO procesarDevolucion(UUID ventaId, DevolucionRequestDTO dto) {
        // 1. Validar existencia
        Venta ventaOriginal = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la venta original con ID: " + ventaId));

        // 2. Instanciar usando el constructor de dominio (No usamos setters)
        Devolucion devolucion = new Devolucion(ventaOriginal);

        // 3. Procesar cada ítem
        for (ItemDevolucionRequestDTO item : dto.items()) {
            Producto producto = productoRepository.findById(item.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + item.productoId()));

            // Validación de negocio: ¿Existe en la venta y hay cantidad suficiente?
            DetalleVenta detalleOriginal = validarExistenciaEnVenta(ventaOriginal, producto, item.cantidad());

            // 4. Gestión de Stock
            stockService.egresar(producto.getId(), item.cantidad());

            // 5. Instanciar Detalle usando constructor de dominio (cálculos automáticos)
            // Aquí inyectamos los precios históricos de la venta original
            DetalleDevolucion detalleDev = new DetalleDevolucion(
                    producto,
                    item.cantidad(),
                    detalleOriginal.getPrecioUnitarioFacturado(),
                    detalleOriginal.getPorcentajeIva()
            );

            // Sincronizamos bidireccionalmente
            devolucion.agregarDetalle(detalleDev);
        }

        // 6. Guardar y retornar
        Devolucion devGuardada = devolucionRepository.save(devolucion);

        return convertirADTO(devGuardada);
    }

    private DetalleVenta validarExistenciaEnVenta(Venta venta, Producto producto, BigDecimal cantidadADevolver) {
        DetalleVenta detalle = venta.getDetalles().stream()
                .filter(dv -> dv.getProducto().getId().equals(producto.getId()))
                .findFirst()
                .orElseThrow(() -> new BusinessRuleException("El producto " + producto.getNombre() + " no está en esta venta."));

        if (cantidadADevolver.compareTo(detalle.getCantidad()) > 0) {
            throw new BusinessRuleException("Error: La cantidad a devolver supera lo comprado.");
        }

        return detalle;
    }

    @Transactional(readOnly = true)
    public List<DevolucionResponseDTO> listarPorVenta(UUID ventaId) {
        return devolucionRepository.findByVentaId(ventaId).stream()
                .map(this::convertirADTO)
                .toList();
    }

    // Ahora incluye todos los desgloses impositivos de la Nota de Crédito
    private DevolucionResponseDTO convertirADTO(Devolucion d) {
        List<DetalleDevolucionResponseDTO> detallesDTO = d.getDetalles().stream()
                .map(det -> new DetalleDevolucionResponseDTO(
                        det.getId(),
                        det.getProducto().getId(),
                        det.getProducto().getNombre(),
                        det.getCantidad(),
                        det.getPrecioUnitarioDevuelto(),
                        det.getPorcentajeIva(),
                        det.getMontoIva(),
                        det.getSubtotalNeto(),
                        det.getTotal()
                )).toList();

        return new DevolucionResponseDTO(
                d.getId(),
                d.getVenta().getId(),
                d.getFechaHora(),
                d.getSubtotalNeto(),
                d.getTotalIva(),
                d.getTotal(),
                detallesDTO
        );
    }
}