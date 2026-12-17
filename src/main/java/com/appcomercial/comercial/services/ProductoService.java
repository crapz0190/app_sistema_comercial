package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseRequestDTO;
import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseResponseDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ConflictException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Categoria;
import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.models.catalogo.ProductoUnitario;
import com.appcomercial.comercial.repositories.CategoriaRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional
    public void inhabilitarProducto(UUID id) {
        // 1. Buscamos el producto
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        // 2. En lugar de borrarlo, lo "desactivamos"
        producto.setActivo(false);
    }

    @Transactional
    public void habilitarProducto(UUID id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));

        producto.setActivo(true);
    }

    @Transactional(readOnly = true)
    public <T extends Producto> List<ProductoBaseResponseDTO> listarPorTipoYEstado(Class<T> tipoClase, boolean activo) {
        return productoRepository.findByTipoYEstado(tipoClase, activo).stream()
                .map(this::convertirADto)
                .toList();
    }

    @Transactional
    public <T extends Producto> ProductoBaseResponseDTO modificar(UUID id, ProductoBaseRequestDTO dto, Class<T> tipoClase) {
        Producto base = productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
        // 1. Verificamos que el producto coincida con el tipo esperado (Unitario, Pesable, etc.)
        if (!tipoClase.isInstance(base)) {
            // Obtenemos el nombre de la clase (ej. "ProductoUnitario") para el mensaje
            throw new BusinessRuleException("El ID provisto no pertenece a un " + tipoClase.getSimpleName() + ".");
        }

        // 2. Casteo seguro al tipo específico
        T producto = tipoClase.cast(base);

        // 3. Validación de código de barras mutado
        String nuevoCodigo = dto.codigoBarras() != null ? dto.codigoBarras().trim() : null;
        String codigoActual = producto.getCodigoBarras();

        if (!Objects.equals(codigoActual, nuevoCodigo) && nuevoCodigo != null && productoRepository.existsByCodigoBarras(nuevoCodigo)) {
            throw new ConflictException("El nuevo código de barras ya está asignado a otro producto.");
        }

        // 4. Búsqueda de categoría
        Categoria categoria = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + dto.categoriaId()));

        // 5. Actualización de datos comunes
        producto.setNombre(dto.nombre().trim());
        producto.setCodigoBarras(nuevoCodigo);
        producto.setPrecioCosto(dto.precioCosto());
        producto.setPrecioEfectivo(dto.precioEfectivo());
        producto.setPorcentajeRecargoCredito(dto.porcentajeRecargoCredito());
        producto.setPorcentajeRecargoDebito(dto.porcentajeRecargoDebito());
        producto.setPorcentajeIva(dto.porcentajeIva());
        producto.setCategoria(categoria);

        // Hibernate detectará los cambios automáticamente (Dirty Checking)
        return convertirADto(producto);
    }

    @Transactional(readOnly = true)
    public Optional<ProductoBaseResponseDTO> buscarParaAlta(String codigo) {
        return productoRepository.findByCodigoBarras(codigo.trim())
                //.filter(p -> p instanceof ProductoUnitario)
                .map(this::convertirADto);
    }

    @Transactional(readOnly = true)
    public ProductoBaseResponseDTO buscarPorCodigoBarras(String codigo) {
        Producto producto = productoRepository.findByCodigoBarras(codigo.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con el código: " + codigo));

        if (!producto.isActivo()) {
            throw new BusinessRuleException("El producto se encuentra inhabilitado.");
        }

        /*if (!(producto instanceof ProductoUnitario)) {
            throw new BusinessRuleException("El código no corresponde a un producto unitario.");
        }*/

        return this.convertirADto(producto);
    }

    /**
     * Recibe el padre 'Producto'. Funciona mágicamente para cualquier hijo
     * gracias al polimorfismo, extrayendo los cálculos que ya hace el modelo.
     */
    public ProductoBaseResponseDTO convertirADto(Producto producto) {
        return new ProductoBaseResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecioCosto(),
                producto.getPrecioEfectivo(),
                producto.getPorcentajeRecargoCredito(),
                producto.getPorcentajeRecargoDebito(),
                producto.getPrecioCredito(),
                producto.getPrecioDebito(),
                producto.getPorcentajeIva(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre(),
                producto.getCodigoBarras(),
                producto.isActivo(),
                producto.isPesable()
        );
    }

}
