package com.crediya.service;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.time.LocalDate;
import java.util.List;

/** Estrategia común para generar una clase de reporte de cartera. */
public interface Reporte {
    String generar(List<Prestamo> prestamos, List<Pago> pagos, LocalDate fechaConsulta);
}
