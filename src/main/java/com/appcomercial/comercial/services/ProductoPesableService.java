package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseRequestDTO;
import com.appcomercial.comercial.dtos.productoGeneralDtos.ProductoBaseResponseDTO;
import com.appcomercial.comercial.exceptions.ConflictException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Categoria;
import com.appcomercial.comercial.models.catalogo.ProductoPesable;
import com.appcomercial.comercial.repositories.CategoriaRepository;
import com.appcomercial.comercial.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductoPesableService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoService productoService;

    @Transactional(readOnly = true)
    public List<ProductoBaseResponseDTO> listarActivos() {
        return productoService.listarPorTipoYEstado(ProductoPesable.class, true);
    }

    @Transactional(readOnly = true)
    public List<ProductoBaseResponseDTO> listarInactivos() {
        return productoService.listarPorTipoYEstado(ProductoPesable.class, false);
    }

    @Transactional
    public ProductoBaseResponseDTO guardar(ProductoBaseRequestDTO dto) {
        String codigo = dto.codigoBarras().trim();
        // Verificar unicidad SOLO en activos
        validarCodigoUnico(codigo);

        // 1. Buscamos la categoría obligatoria
        Categoria categoria = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + dto.categoriaId()));

        // 2. Instanciamos el producto usando el constructor completo (adiós a popularDatosBasicos)
        ProductoPesable producto = new ProductoPesable(
                dto.nombre().trim(),
                dto.precioCosto(),
                dto.precioEfectivo(),
                dto.porcentajeRecargoCredito(),
                dto.porcentajeRecargoDebito(),
                dto.porcentajeIva(),
                categoria,
                dto.codigoBarras().trim() // Con el @NotBlank del DTO, es seguro usar .trim() directamente
        );

        // 3. Guardamos y devolvemos
        return productoService.convertirADto(productoRepository.save(producto));
    }

    private void validarCodigoUnico(String codigo) {
        if (productoRepository.existsByCodigoBarrasAndActivoTrue(codigo)) {
            throw new ConflictException("Ya existe un producto activo con este código de barras.");
        }
    }

    @Transactional
    public ProductoBaseResponseDTO modificar(UUID id, ProductoBaseRequestDTO dto) {
        return productoService.modificar(id, dto, ProductoPesable.class);
    }
}
