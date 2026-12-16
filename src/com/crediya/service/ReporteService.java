package com.crediya.service;

import com.crediya.model.Cliente;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Prestamo;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/** Consultas de cartera construidas con Stream y expresiones lambda. */
public class ReporteService {
    public List<Prestamo> prestamosActivos(List<Prestamo> prestamos) {
        return prestamos.stream().filter(p -> p.getEstado() == EstadoPrestamo.PENDIENTE)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .collect(Collectors.toList());
    }

    public List<Prestamo> prestamosVencidos(List<Prestamo> prestamos, LocalDate fechaConsulta) {
        return prestamos.stream().filter(p -> p.getEstado() == EstadoPrestamo.PENDIENTE)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .filter(p -> p.getFechaVencimiento().isBefore(fechaConsulta))
                .collect(Collectors.toList());
    }

    public List<Cliente> clientesMorosos(List<Prestamo> prestamos, LocalDate fechaConsulta) {
        return prestamosVencidos(prestamos, fechaConsulta).stream()
                .map(Prestamo::getCliente).distinct().collect(Collectors.toList());
    }
}
