package com.crediya.service;

import com.crediya.model.Cliente;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/** Lista clientes y préstamos vencidos desde entidades cargadas en memoria. */
public class ReporteMorosos implements Reporte {
    @Override
    public String generar(List<Prestamo> prestamos, List<Pago> pagos, LocalDate fechaConsulta) {
        List<Prestamo> vencidos = prestamos.stream()
                .filter(p -> p.getEstado() != EstadoPrestamo.CANCELADO)
                .filter(p -> p.getEstado() != EstadoPrestamo.PAGADO)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .filter(p -> p.getFechaVencimiento().isBefore(fechaConsulta))
                .collect(Collectors.toList());
        List<Cliente> clientesMorosos = vencidos.stream().map(Prestamo::getCliente)
                .distinct().collect(Collectors.toList());

        StringBuilder texto = new StringBuilder();
        texto.append("=== CLIENTES MOROSOS ===\nFecha de consulta: ")
                .append(fechaConsulta).append("\nClientes: ").append(clientesMorosos.size())
                .append(" | Préstamos vencidos: ").append(vencidos.size()).append("\n\n");
        if (clientesMorosos.isEmpty()) {
            texto.append("No hay clientes morosos.\n");
        } else {
            for (Cliente cliente : clientesMorosos) {
                texto.append("Cliente: ").append(cliente.getNombre())
                        .append(" | Documento: ").append(cliente.getDocumento()).append('\n');
                vencidos.stream().filter(p -> p.getCliente().getId() == cliente.getId())
                        .forEach(p -> texto.append("  Préstamo #").append(p.getId())
                                .append(" | Venció: ").append(p.getFechaVencimiento())
                                .append(" | Días de mora: ")
                                .append(ChronoUnit.DAYS.between(p.getFechaVencimiento(), fechaConsulta))
                                .append(" | Saldo: ").append(FormatoReportes.moneda(p.getSaldoPendiente())).append('\n'));
            }
        }
        return texto.toString();
    }
}
