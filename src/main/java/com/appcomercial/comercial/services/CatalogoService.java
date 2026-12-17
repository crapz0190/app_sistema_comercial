package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.catalogoDtos.ProductoConsultaDTO;
import com.appcomercial.comercial.exceptions.BusinessRuleException;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.ProductoPromocional;
import com.appcomercial.comercial.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CatalogoService {
    private final ProductoRepository productoRepository;

    public ProductoConsultaDTO buscarProducto(String codigo) {
        return productoRepository.findByCodigoBarras(codigo)
                .map(producto -> {
                    if (!producto.isActivo()) {
                        throw new BusinessRuleException("El producto está inhabilitado.");
                    }

                    // Convertimos a DTO (esto elimina la recursión automáticamente)
                    return new ProductoConsultaDTO(
                            producto.getId(),
                            producto.getNombre(),
                            producto.getCodigoBarras(),
                            producto.getPrecioEfectivo(),
                            producto instanceof ProductoPromocional
                    );
                })
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
    }
}