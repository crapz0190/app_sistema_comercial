package com.appcomercial.comercial.services;

import com.appcomercial.comercial.dtos.reporteFiscalDtos.ReporteFinancieroResponseDTO;
import com.appcomercial.comercial.dtos.reporteFiscalDtos.ReporteFiscalResponseDTO;
import com.appcomercial.comercial.models.compras.EstadoCompra;
import com.appcomercial.comercial.models.compras.TipoFactura;
import com.appcomercial.comercial.models.ventas.MetodoPago;
import com.appcomercial.comercial.repositories.CompraRepository;
import com.appcomercial.comercial.repositories.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final CompraRepository compraRepository;
    private final VentaRepository ventaRepository;

    @Transactional(readOnly = true)
    public ReporteFiscalResponseDTO generarReporteFiscal(LocalDateTime inicio, LocalDateTime fin) {

        // 🚨 CORRECCIÓN CLAVE: Definimos qué comprobantes generan Crédito Fiscal y Percepciones computables
        List<TipoFactura> facturasComputables = List.of(TipoFactura.FACTURA_A, TipoFactura.FACTURA_M);

        // El Neto general podés traerlo de todas (para saber tus costos totales),
        // pero podrías también querer separarlo en "Neto Gravado" (A/M) y "Neto Exento/No Gravado" (B/C).
        // Por ahora, asumimos que querés el costo neto total de las compras:
        BigDecimal comprasNeto = getZeroIfNull(compraRepository.sumSubtotalNetoBetweenDates(inicio, fin, EstadoCompra.CONSOLIDADA));

        // 🚨 CORRECCIÓN: El IVA y Percepciones SOLO se suman si vienen de Facturas A o M
        BigDecimal comprasIva = getZeroIfNull(compraRepository.sumTotalIvaBetweenDatesAndTipos(inicio, fin, EstadoCompra.CONSOLIDADA, facturasComputables));
        BigDecimal percepcionesIva = getZeroIfNull(compraRepository.sumPercepcionesIvaBetweenDatesAndTipos(inicio, fin, EstadoCompra.CONSOLIDADA, facturasComputables));
        BigDecimal percepcionesIibb = getZeroIfNull(compraRepository.sumPercepcionesIibbBetweenDatesAndTipos(inicio, fin, EstadoCompra.CONSOLIDADA, facturasComputables));

        // Ventas
        BigDecimal ventasNeto = getZeroIfNull(ventaRepository.sumSubtotalNetoBetweenDates(inicio, fin));
        BigDecimal ventasIva = getZeroIfNull(ventaRepository.sumTotalIvaBetweenDates(inicio, fin));

        // Cálculo del Saldo de IVA: Débito (Ventas) - Crédito (Compras A/M) - Retenciones/Percepciones
        BigDecimal saldoIva = ventasIva.subtract(comprasIva).subtract(percepcionesIva);

        return new ReporteFiscalResponseDTO(
                ventasNeto, ventasIva, comprasNeto, comprasIva, percepcionesIva, percepcionesIibb, saldoIva
        );
    }

    @Transactional(readOnly = true)
    public ReporteFinancieroResponseDTO generarReporteFinanciero(LocalDateTime inicio, LocalDateTime fin) {
        BigDecimal totalGeneral = getZeroIfNull(ventaRepository.sumTotalBetweenDates(inicio, fin));

        BigDecimal efectivo = getZeroIfNull(ventaRepository.sumTotalByMedioPagoBetweenDates(inicio, fin, MetodoPago.EFECTIVO));
        BigDecimal debito = getZeroIfNull(ventaRepository.sumTotalByMedioPagoBetweenDates(inicio, fin, MetodoPago.TARJETA_DEBITO));
        BigDecimal credito = getZeroIfNull(ventaRepository.sumTotalByMedioPagoBetweenDates(inicio, fin, MetodoPago.TARJETA_CREDITO));
        BigDecimal transferencia = getZeroIfNull(ventaRepository.sumTotalByMedioPagoBetweenDates(inicio, fin, MetodoPago.TRANSFERENCIA));
        BigDecimal cuentaCorriente = getZeroIfNull(ventaRepository.sumTotalByMedioPagoBetweenDates(inicio, fin, MetodoPago.CUENTA_CORRIENTE));

        return new ReporteFinancieroResponseDTO(
                totalGeneral, efectivo, debito, credito, transferencia, cuentaCorriente
        );
    }

    private BigDecimal getZeroIfNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}