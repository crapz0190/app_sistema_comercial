package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.stockDtos.StockResponseDTO;
import com.appcomercial.comercial.dtos.stockDtos.StockUpdateRequestDTO;
import com.appcomercial.comercial.exceptions.ResourceNotFoundException;
import com.appcomercial.comercial.models.catalogo.Producto;
import com.appcomercial.comercial.models.inventario.Stock;
import com.appcomercial.comercial.repositories.ProductoRepository;
import com.appcomercial.comercial.repositories.StockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final ProductoRepository productoRepository;

    @Transactional
    public void ingresar(UUID productoId, BigDecimal cantidad) {
        Stock stock = obtenerOcrear(productoId);
        stock.ingresarMercaderia(cantidad);
    }

    @Transactional
    public void egresar(UUID productoId, BigDecimal cantidad) {
        Stock stock = stockRepository.findByProductoId(productoId)
                .orElseGet(() -> {
                    // Si falla el stock, buscamos el producto para obtener el nombre
                    String nombre = productoRepository.findById(productoId)
                            .map(p -> p.getNombre())
                            .orElse("Producto desconocido");
                    throw new ResourceNotFoundException("No se encontró stock para el producto: " + nombre);
                });
        stock.egresarMercaderia(cantidad);
    }

    @Transactional
    public StockResponseDTO configurarLimites(UUID productoId, StockUpdateRequestDTO dto) {
        Stock stock = obtenerOcrear(productoId);
        stock.configurarLimites(dto.stockMinimo(), dto.stockMaximo());
        return convertirADTO(stock);
    }

    @Transactional(readOnly = true)
    public List<StockResponseDTO> listarAlertas() {
        return stockRepository.findProductosConStockBajo().stream().map(this::convertirADTO).toList();
    }

    @Transactional(readOnly = true)
    public List<StockResponseDTO> listarTodo() {
        return stockRepository.findAllWithProducto().stream().map(this::convertirADTO).toList();
    }

    private Stock obtenerOcrear(UUID productoId) {
        return stockRepository.findByProductoId(productoId)
                .orElseGet(() -> {
                    Producto prod = productoRepository.findById(productoId)
                            .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado"));
                    return stockRepository.save(new Stock(prod));
                });
    }

    private StockResponseDTO convertirADTO(Stock s) {
        return new StockResponseDTO(s.getId(), s.getProducto().getId(), s.getProducto().getNombre(),
                s.getProducto().getPrecioCosto(), s.getProducto().getPrecioEfectivo(),
                s.getCantidadActual(), s.getStockMinimo(), s.getStockMaximo(), s.necesitaReposicion());
    }
}