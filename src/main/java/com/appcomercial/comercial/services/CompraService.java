package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.compraDtos.CompraRequestDTO;
import com.appcomercial.comercial.dtos.compraDtos.CompraResponseDTO;
import com.appcomercial.comercial.dtos.compraDtos.DetalleCompraRequestDTO;
import com.appcomercial.comercial.dtos.compraDtos.DetalleCompraResponseDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.models.catalogo.ProductoPromocional;
import com.appcomercial.comercial.models.compras.Compra;
import com.appcomercial.comercial.models.compras.DetalleCompra;
import com.appcomercial.comercial.models.compras.EstadoCompra;
import com.appcomercial.comercial.models.compras.Proveedor;
import com.appcomercial.comercial.repositories.CompraRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import com.appcomercial.comercial.repositories.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompraService {
    private final CompraRepository compraRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;
    private final StockService stockService;

    @Transactional
    public CompraResponseDTO registrar(CompraRequestDTO dto) {
        Proveedor proveedor = proveedorRepository.findById(dto.proveedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + dto.proveedorId()));

        if (!proveedor.getActivo()) {
            throw new BusinessRuleException("No se puede registrar la compra: el proveedor '" + proveedor.getRazonSocial() + "' está inactivo.");
        }

        if (dto.tipoFactura() == null) {
            throw new BusinessRuleException("El tipo de factura es obligatorio para registrar la compra.");
        }

        // 1. Usamos el constructor inteligente (asigna el proveedor y la fecha de creación)
        Compra compra = new Compra(proveedor, dto.tipoFactura());

        // 2. Asignación segura de impuestos extra
        compra.setImpuestoInterno(dto.impuestoInterno() != null ? dto.impuestoInterno() : BigDecimal.ZERO);
        compra.setPercepcionIibb(dto.percepcionIibb() != null ? dto.percepcionIibb() : BigDecimal.ZERO);
        compra.setPercepcionIva(dto.percepcionIva() != null ? dto.percepcionIva() : BigDecimal.ZERO);

        // 3. Procesamos los detalles. (¡La compra se autocalcula por dentro!)
        procesarDetalles(compra, dto.detalles());

        Compra guardada = compraRepository.save(compra);
        return convertirADTO(guardada);
    }

    @Transactional
    public CompraResponseDTO modificar(UUID id, CompraRequestDTO dto) {
        Compra compra = compraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compra no encontrada con ID: " + id));

        if (compra.getEstado() == EstadoCompra.CONSOLIDADA) {
            throw new BusinessRuleException("No se puede modificar esta compra: ya fue consolidada y su stock impactado.");
        }

        Proveedor proveedor = proveedorRepository.findById(dto.proveedorId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con ID: " + dto.proveedorId()));

        if (dto.tipoFactura() == null) {
            throw new BusinessRuleException("El tipo de factura es obligatorio para modificar la compra.");
        }

        compra.setProveedor(proveedor);
        compra.setTipoFactura(dto.tipoFactura());

        compra.setImpuestoInterno(dto.impuestoInterno() != null ? dto.impuestoInterno() : BigDecimal.ZERO);
        compra.setPercepcionIibb(dto.percepcionIibb() != null ? dto.percepcionIibb() : BigDecimal.ZERO);
        compra.setPercepcionIva(dto.percepcionIva() != null ? dto.percepcionIva() : BigDecimal.ZERO);

        // Limpiamos los detalles viejos (orphanRemoval = true en la entidad los borrará de la BD)
        compra.getDetalles().clear();

        // Al agregar los nuevos, la compra recalculará todos sus totales automáticamente
        procesarDetalles(compra, dto.detalles());

        return convertirADTO(compra);
    }

    // Controller (Consolidación Manual)
    @Transactional
    public CompraResponseDTO consolidarCompra(UUID id) {
        // 1. Buscamos la compra
        Compra compra = compraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compra no encontrada con ID: " + id));

        // 2. Validamos que no se intente consolidar dos veces
        if (compra.getEstado() == EstadoCompra.CONSOLIDADA) {
            throw new BusinessRuleException("La compra ya se encuentra consolidada y el stock fue actualizado.");
        }

        // 3. Reutilizamos la lógica atómica del Scheduler
        this.consolidarCompraScheduler(compra);

        // 4. Retornamos el DTO actualizado al Frontend
        return convertirADTO(compra);
    }

    // Scheduler (Consolidación Automática)
    @Transactional
    public void consolidarCompraScheduler(Compra compra) {
        // Cambiamos estado
        compra.setEstado(EstadoCompra.CONSOLIDADA);

        // Impactamos stock
        for (DetalleCompra detalle : compra.getDetalles()) {
            // A) Impactar stock
            stockService.ingresar(detalle.getProducto().getId(), detalle.getCantidad());

            // B) Actualizar el precioCosto del producto con el valor de la compra
            Producto producto = detalle.getProducto();
            producto.setPrecioCosto(detalle.getPrecioCosto());

            // C) Guardamos el producto para que JPA detecte el cambio y lo persista
            productoRepository.save(producto);
        }

        // Guardamos el cambio de estado
        compraRepository.save(compra);
    }

    @Transactional(readOnly = true)
    public List<CompraResponseDTO> listar() {
        return compraRepository.findAll().stream()
                .map(this::convertirADTO)
                .toList();
    }

    /**
     * METODO AUXILIAR REUTILIZABLE
     * Delega el instanciado a los constructores inteligentes y la relación al modelo.
     */
    private void procesarDetalles(Compra compra, List<DetalleCompraRequestDTO> detallesDto) {
        for (DetalleCompraRequestDTO detDto : detallesDto) {
            Producto producto = productoRepository.findById(detDto.productoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + detDto.productoId()));

            if (producto instanceof ProductoPromocional) {
                throw new BusinessRuleException("No se pueden registrar compras de productos promocionales (combos): " + producto.getNombre());
            }

            BigDecimal cantidad = detDto.cantidad() == null ? BigDecimal.ZERO : detDto.cantidad();

            // 1. Instanciamos con el constructor seguro.
            // ¡El DetalleCompra calculará su propio IVA al nacer!
            DetalleCompra detalle = new DetalleCompra(
                    producto,
                    cantidad,
                    detDto.precioCosto(),
                    detDto.porcentajeIva()
            );

            // 2. Delegamos la vinculación.
            // Al hacer esto, la Compra suma el detalle y recalcula sus propios totales al instante.
            compra.agregarDetalle(detalle);
        }
    }

    private CompraResponseDTO convertirADTO(Compra compra) {
        List<DetalleCompraResponseDTO> detallesDTO = compra.getDetalles().stream()
                .map(d -> new DetalleCompraResponseDTO(
                        d.getId(),
                        d.getProducto().getId(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getPrecioCosto(),
                        d.getPorcentajeIva(),
                        d.getMontoIva(),
                        d.getSubtotalNeto(), // Obtenido del metodo del modelo
                        d.getSubtotalNeto().add(d.getMontoIva()) // Subtotal con IVA incluido
                )).toList();

        return new CompraResponseDTO(
                compra.getId(),
                compra.getFechaHora(),
                compra.getTipoFactura(),
                compra.getEstado(),
                compra.getSubtotalNeto(),
                compra.getTotalIva(),
                compra.getImpuestoInterno(),
                compra.getPercepcionIibb(),
                compra.getPercepcionIva(),
                compra.getTotal(),
                compra.getProveedor().getId(),
                compra.getProveedor().getRazonSocial(),
                detallesDTO
        );
    }
}