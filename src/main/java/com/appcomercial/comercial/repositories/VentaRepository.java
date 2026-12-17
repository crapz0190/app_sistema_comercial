package com.appcomercial.comercial.repositories;

import com.appcomercial.comercial.models.ventas.MetodoPago;
import com.appcomercial.comercial.models.ventas.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface VentaRepository extends JpaRepository<Venta, UUID> {
    List<Venta> findByClienteDni(String dni);

    List<Venta> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);

    // METODOS PARA REPORTES FISCALES: Suman la base imponible y el débito fiscal de IVA
    @Query("SELECT SUM(v.subtotalNeto) FROM Venta v WHERE v.fechaHora BETWEEN :inicio AND :fin")
    BigDecimal sumSubtotalNetoBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT SUM(v.totalIva) FROM Venta v WHERE v.fechaHora BETWEEN :inicio AND :fin")
    BigDecimal sumTotalIvaBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.fechaHora BETWEEN :inicio AND :fin")
    BigDecimal sumTotalBetweenDates(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    // METODO PARA REPORTE FINANCIERO: Suma los ingresos segmentando según caja (Efectivo, Débito, Crédito, etc.)
    @Query("SELECT SUM(v.total) FROM Venta v WHERE v.fechaHora BETWEEN :inicio AND :fin AND v.medioPago = :medioPago")
    BigDecimal sumTotalByMedioPagoBetweenDates(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin,
            @Param("medioPago") MetodoPago medioPago
    );

    // REPORTE: Productos más vendidos en un rango de fechas
    @Query("SELECT d.producto.id, d.producto.nombre, SUM(d.cantidad) " +
            "FROM Venta v JOIN v.detalles d " +
            "WHERE v.fechaHora BETWEEN :inicio AND :fin " +
            "GROUP BY d.producto.id, d.producto.nombre " +
            "ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> findTopProductosVendidosBetweenDates(
            @Param("inicio") LocalDateTime inicio,
            @Param("fin") LocalDateTime fin
    );
}
