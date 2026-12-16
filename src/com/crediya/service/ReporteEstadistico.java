package com.crediya.service;

import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/** Resumen estadístico calculado mediante Stream API. */
public class ReporteEstadistico implements Reporte {
    @Override
    public String generar(List<Prestamo> prestamos, List<Pago> pagos, LocalDate fechaConsulta) {
        long cantidadPagados = prestamos.stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.PAGADO).count();
        double porcentajePagados = prestamos.isEmpty() ? 0.0
                : cantidadPagados * 100.0 / prestamos.size();
        double promedioMora = prestamos.stream()
                .filter(p -> p.getEstado() != EstadoPrestamo.CANCELADO)
                .filter(p -> p.getEstado() != EstadoPrestamo.PAGADO)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .filter(p -> p.getFechaVencimiento().isBefore(fechaConsulta))
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getFechaVencimiento(), fechaConsulta))
                .average().orElse(0.0);
        long clientesActivos = prestamos.stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.PENDIENTE)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .map(p -> p.getCliente().getId()).distinct().count();

        return String.format(Locale.forLanguageTag("es-CO"),
                "=== RESUMEN ESTADÍSTICO ===%nFecha de consulta: %s%n"
                + "Préstamos pagados: %d de %d (%.2f%%)%n"
                + "Promedio de días de mora: %.1f días%n"
                + "Clientes activos con saldo pendiente: %d%n",
                fechaConsulta, cantidadPagados, prestamos.size(), porcentajePagados,
                promedioMora, clientesActivos);
    }
}
