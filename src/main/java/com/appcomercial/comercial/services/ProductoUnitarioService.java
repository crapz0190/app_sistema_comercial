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
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Validated
public class ProductoUnitarioService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoService productoService;

    @Transactional(readOnly = true)
    public List<ProductoBaseResponseDTO> listarActivos() {
        return productoService.listarPorTipoYEstado(ProductoUnitario.class, true);
    }

    @Transactional(readOnly = true)
    public List<ProductoBaseResponseDTO> listarInactivos() {
        return productoService.listarPorTipoYEstado(ProductoUnitario.class, false);
    }

    @Transactional
    public ProductoBaseResponseDTO guardar(@Valid ProductoBaseRequestDTO dto) {
        String codigo = dto.codigoBarras().trim();
        validarCodigoUnico(codigo);

        // 1. Buscamos la categoría (ahora es requisito estricto para el constructor)
        Categoria categoria = categoriaRepository.findById(dto.categoriaId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + dto.categoriaId()));

        // 2. Instanciamos el producto usando el constructor completo
        // ¡Adiós al objeto vacío y a popularDatosBasicos!
        ProductoUnitario producto = new ProductoUnitario(
                dto.nombre().trim(),
                dto.precioCosto(),
                dto.precioEfectivo(),
                dto.porcentajeRecargoCredito(),
                dto.porcentajeRecargoDebito(),
                dto.porcentajeIva(),
                categoria,
                dto.codigoBarras().trim()
        );

        // 3. Guardamos y convertimos a DTO
        return productoService.convertirADto(productoRepository.save(producto));
    }

    private void validarCodigoUnico(String codigo) {
        if (productoRepository.existsByCodigoBarrasAndActivoTrue(codigo)) {
            throw new ConflictException("Ya existe un producto activo con este código de barras.");
        }
    }

    @Transactional
    public ProductoBaseResponseDTO modificar(UUID id, @Valid ProductoBaseRequestDTO dto) {
        return productoService.modificar(id, dto, ProductoUnitario.class);
    }
}