package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.productoPromocionalDtos.ProductoPromocionDetalleRequestDTO;
import com.appcomercial.comercial.dtos.productoPromocionalDtos.ProductoPromocionDetalleResponseDTO;
import com.appcomercial.comercial.dtos.productoPromocionalDtos.ProductoPromocionalRequestDTO;
import com.appcomercial.comercial.dtos.productoPromocionalDtos.ProductoPromocionalResponseDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ConflictException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.*;
import com.appcomercial.comercial.repositories.CategoriaRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoPromocionalService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoService productoService;

    @Transactional(readOnly = true)
    public List<ProductoPromocionalResponseDTO> listarActivos() {
        return listarPorTipoYEstado(ProductoPromocional.class, true);
    }

    @Transactional(readOnly = true)
    public List<ProductoPromocionalResponseDTO> listarInactivos() {
        return listarPorTipoYEstado(ProductoPromocional.class, false);
    }

    @Transactional
    public ProductoPromocionalResponseDTO guardar(ProductoPromocionalRequestDTO dto) {
        var datosBasicos = dto.datosBasicos();
        String codigo = datosBasicos.codigoBarras().trim();

        // Verificar unicidad SOLO en activos
       validarCodigoUnico(codigo);

        Categoria categoria = categoriaRepository.findById(datosBasicos.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + datosBasicos.categoriaId()));

        // 1. Instanciamos con el constructor completo (eliminamos el popularDatosBasicos)
        ProductoPromocional combo = new ProductoPromocional(
                datosBasicos.nombre().trim(),
                datosBasicos.precioCosto(),
                datosBasicos.precioEfectivo(),
                datosBasicos.porcentajeRecargoCredito(),
                datosBasicos.porcentajeRecargoDebito(),
                datosBasicos.porcentajeIva(),
                categoria,
                datosBasicos.codigoBarras().trim(),
                dto.fechaDesde(),
                dto.fechaHasta()
        );

        // 2. Procesamos la receta (usando el nuevo metodo helper)
        this.procesarIngredientesCombo(combo, dto.productosIncluidos());

        return convertirADTO(productoRepository.save(combo));
    }

    private void validarCodigoUnico(String codigo) {
        if (productoRepository.existsByCodigoBarrasAndActivoTrue(codigo)) {
            throw new ConflictException("Ya existe un producto activo con este código de barras.");
        }
    }

    @Transactional(readOnly = true)
    public ProductoPromocionalResponseDTO buscarPorCodigo(String codigo) {
        Producto producto = productoRepository.findByCodigoBarras(codigo.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Combo promocional no encontrado con el código: " + codigo));

        if (!producto.isActivo()) {
            throw new ConflictException("El producto se encuentra inhabilitado.");
        }

        // Validación exhaustiva de negocio para la caja registradora
        if (!(producto instanceof ProductoPromocional)) {
            throw new BusinessRuleException("El código no corresponde a un producto promocional.");
        }

        return convertirADTO((ProductoPromocional) producto);
    }

    // Metodo auxiliar privado para modularizar el bucle de ingredientes de la receta
    private void procesarIngredientesCombo(ProductoPromocional combo, List<ProductoPromocionDetalleRequestDTO> detallesDto) {
        // 1. Extraer IDs y buscar todos los productos de un solo golpe
        List<UUID> ids = detallesDto.stream().map(ProductoPromocionDetalleRequestDTO::productoAsociadoId).toList();
        List<Producto> productosEncontrados = productoRepository.findAllById(ids);

        // 2. Verificar que todos los productos existen
        if (productosEncontrados.size() != detallesDto.size()) {
            throw new ResourceNotFoundException("Uno o más productos componentes no fueron encontrados.");
        }

        // 3. Mapear para acceso rápido
        var mapaProductos = productosEncontrados.stream()
                .collect(Collectors.toMap(Producto::getId, p -> p));

        for (ProductoPromocionDetalleRequestDTO detDto : detallesDto) {
            Producto prodAsociado = mapaProductos.get(detDto.productoAsociadoId());

            if (prodAsociado instanceof ProductoPromocional) {
                throw new BusinessRuleException("Error: No se pueden incluir productos promocionales dentro de otra promoción.");
            }

            // Usamos el nuevo constructor de Detalle y el metodo helper del Combo
            ProductoPromocionDetalle detalle = new ProductoPromocionDetalle(prodAsociado, detDto.cantidadIncluida());
            combo.agregarDetalle(detalle);
        }
    }

    @Transactional(readOnly = true)
    private <T extends ProductoPromocional> List<ProductoPromocionalResponseDTO> listarPorTipoYEstado(Class<T> tipoClase, boolean activo) {
        return productoRepository.findByTipoYEstado(tipoClase, activo).stream()
                .map(this::convertirADTO)
                .toList();
    }

    private ProductoPromocionalResponseDTO convertirADTO(ProductoPromocional combo) {
        List<ProductoPromocionDetalleResponseDTO> detallesDTO = combo.getProductosIncluidos().stream()
                .map(d -> new ProductoPromocionDetalleResponseDTO(
                        d.getId(),
                        d.getProductoAsociado().getId(),
                        d.getProductoAsociado().getNombre(),
                        d.getProductoAsociado().getTipoProducto(), // Ej: "UNITARIO" o "PESABLE"
                        d.getCantidadIncluida()
                )).toList();

        return new ProductoPromocionalResponseDTO(
                combo.getId(),
                combo.getNombre(),
                combo.getPrecioEfectivo(),
                combo.getPorcentajeRecargoCredito(),
                combo.getPorcentajeRecargoDebito(),
                combo.getPrecioCredito(),
                combo.getPrecioDebito(),
                combo.getCategoria().getId(),
                combo.getCategoria().getNombre(),
                combo.getFechaDesde(),
                combo.getFechaHasta(),
                combo.getCodigoBarras(),
                combo.isActivo(),
                detallesDTO
        );
    }
}
