package com.crediya.service;

import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Reporte de estado y valores generales de la cartera. */
public class ReporteGeneral implements Reporte {
    @Override
    public String generar(List<Prestamo> prestamos, List<Pago> pagos, LocalDate fechaConsulta) {
        List<Prestamo> activos = prestamos.stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.PENDIENTE)
                .filter(p -> !p.getFechaVencimiento().isBefore(fechaConsulta))
                .collect(Collectors.toList());
        List<Prestamo> vencidos = prestamos.stream()
                .filter(p -> p.getEstado() != EstadoPrestamo.CANCELADO)
                .filter(p -> p.getEstado() != EstadoPrestamo.PAGADO)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .filter(p -> p.getFechaVencimiento().isBefore(fechaConsulta))
                .collect(Collectors.toList());
        List<Prestamo> cancelados = prestamos.stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.CANCELADO)
                .collect(Collectors.toList());

        BigDecimal capitalPrestado = prestamos.stream().map(Prestamo::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal valorPactado = prestamos.stream().map(Prestamo::getMontoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPagado = pagos.stream().map(Pago::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldoPendiente = prestamos.stream().map(Prestamo::getSaldoPendiente)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal saldoNoCancelado = prestamos.stream()
                .filter(p -> p.getEstado() != EstadoPrestamo.CANCELADO)
                .map(Prestamo::getSaldoPendiente)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        StringBuilder texto = new StringBuilder();
        texto.append("=== REPORTE GENERAL DE PRÉSTAMOS ===\nFecha de consulta: ")
                .append(fechaConsulta).append("\n\n");
        agregarLista(texto, "PRÉSTAMOS ACTIVOS", activos);
        agregarLista(texto, "PRÉSTAMOS VENCIDOS", vencidos);
        agregarLista(texto, "PRÉSTAMOS CANCELADOS", cancelados);
        texto.append("RESUMEN DE VALORES\n")
                .append("Capital total prestado: ").append(FormatoReportes.moneda(capitalPrestado)).append('\n')
                .append("Valor total pactado (capital + interés): ").append(FormatoReportes.moneda(valorPactado)).append('\n')
                .append("Total pagado: ").append(FormatoReportes.moneda(totalPagado)).append('\n')
                .append("Saldo pendiente general (incluye cancelados): ").append(FormatoReportes.moneda(saldoPendiente)).append('\n')
                .append("Saldo pendiente no cancelado: ").append(FormatoReportes.moneda(saldoNoCancelado)).append('\n');
        return texto.toString();
    }

    private void agregarLista(StringBuilder texto, String titulo, List<Prestamo> lista) {
        texto.append(titulo).append(" (").append(lista.size()).append(")\n");
        if (lista.isEmpty()) texto.append("  No hay registros.\n");
        else lista.forEach(p -> texto.append("  ").append(p).append('\n'));
        texto.append('\n');
    }
}
