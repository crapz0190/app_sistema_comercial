package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.inventario.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StockRepository extends JpaRepository<Stock, UUID> {
    // Busca la entidad Stock directamente por el ID del Producto que tiene adentro
    Optional<Stock> findByProductoId(UUID productoId);

    @Query("SELECT s FROM Stock s WHERE s.cantidadActual <= s.stockMinimo")
    List<Stock> findProductosConStockBajo();

    @Query("SELECT s FROM Stock s JOIN FETCH s.producto")
    List<Stock> findAllWithProducto();
}
