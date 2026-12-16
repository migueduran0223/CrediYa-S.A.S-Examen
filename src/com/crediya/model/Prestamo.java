package com.crediya.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/** Representa un préstamo y calcula sus valores a partir del capital e interés. */
public class Prestamo {
    private final int id;
    private final Cliente cliente;
    private final Empleado empleado;
    private final BigDecimal monto;
    private final BigDecimal interes;
    private final int cuotas;
    private final LocalDate fechaInicio;
    private final LocalDate fechaVencimiento;
    private final BigDecimal montoTotal;
    private BigDecimal saldoPendiente;
    private EstadoPrestamo estado;

    public Prestamo(int id, Cliente cliente, Empleado empleado, BigDecimal monto,
                    BigDecimal interes, int cuotas, LocalDate fechaInicio) {
        this(id, cliente, empleado, monto, interes, cuotas, fechaInicio,
                calcularTotal(monto, interes), calcularTotal(monto, interes), EstadoPrestamo.PENDIENTE);
    }

    public Prestamo(int id, Cliente cliente, Empleado empleado, BigDecimal monto,
                    BigDecimal interes, int cuotas, LocalDate fechaInicio,
                    BigDecimal montoTotal, BigDecimal saldoPendiente, EstadoPrestamo estado) {
        if (id <= 0 || cuotas <= 0) throw new IllegalArgumentException("El ID y las cuotas deben ser mayores que cero.");
        Objects.requireNonNull(cliente, "El cliente es obligatorio.");
        Objects.requireNonNull(empleado, "El empleado es obligatorio.");
        Objects.requireNonNull(fechaInicio, "La fecha de inicio es obligatoria.");
        Objects.requireNonNull(monto, "El capital es obligatorio.");
        Objects.requireNonNull(interes, "El interés es obligatorio.");
        if (monto.signum() <= 0 || interes.signum() < 0) throw new IllegalArgumentException("El capital debe ser positivo y el interés no puede ser negativo.");
        Objects.requireNonNull(montoTotal, "El total es obligatorio.");
        Objects.requireNonNull(saldoPendiente, "El saldo es obligatorio.");
        Objects.requireNonNull(estado, "El estado es obligatorio.");
        if (saldoPendiente.signum() < 0 || saldoPendiente.compareTo(montoTotal) > 0)
            throw new IllegalArgumentException("El saldo debe estar entre cero y el monto total.");
        this.id = id;
        this.cliente = cliente;
        this.empleado = empleado;
        this.monto = monto;
        this.interes = interes;
        this.cuotas = cuotas;
        this.fechaInicio = fechaInicio;
        this.fechaVencimiento = fechaInicio.plusMonths(cuotas);
        this.montoTotal = montoTotal;
        this.saldoPendiente = saldoPendiente;
        this.estado = estado;
    }

    private static BigDecimal calcularTotal(BigDecimal monto, BigDecimal interes) {
        BigDecimal interesCalculado = monto.multiply(interes)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        return monto.add(interesCalculado).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularCuotaMensual() {
        return montoTotal.divide(BigDecimal.valueOf(cuotas), 2, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Empleado getEmpleado() { return empleado; }
    public BigDecimal getMonto() { return monto; }
    public BigDecimal getInteres() { return interes; }
    public int getCuotas() { return cuotas; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public BigDecimal getSaldoPendiente() { return saldoPendiente; }
    public EstadoPrestamo getEstado() { return estado; }

    /** Aplica un abono válido y actualiza el saldo y el estado. */
    public void registrarAbono(BigDecimal abono) {
        if (estado == EstadoPrestamo.CANCELADO) {
            throw new IllegalStateException("No se puede abonar a un préstamo cancelado.");
        }
        if (abono == null || abono.signum() <= 0) {
            throw new IllegalArgumentException("El abono debe ser mayor que cero.");
        }
        if (abono.compareTo(saldoPendiente) > 0) {
            throw new IllegalArgumentException("El abono supera el saldo pendiente.");
        }
        saldoPendiente = saldoPendiente.subtract(abono).setScale(2, RoundingMode.HALF_UP);
        if (saldoPendiente.signum() == 0) estado = EstadoPrestamo.PAGADO;
    }

    /** Cancela un préstamo pendiente conservando su saldo como dato histórico. */
    public void cancelar() {
        if (estado != EstadoPrestamo.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden cancelar préstamos pendientes.");
        }
        estado = EstadoPrestamo.CANCELADO;
    }

    /** Revierte una cancelación si no fue posible guardar el cambio. */
    public void restaurarPendiente() {
        if (estado != EstadoPrestamo.CANCELADO) {
            throw new IllegalStateException("El préstamo no está cancelado.");
        }
        estado = EstadoPrestamo.PENDIENTE;
    }

    /** Aplica un pago histórico al reconstruir datos; conserva cancelaciones. */
    public void reconstruirAbono(BigDecimal abono) {
        if (abono == null || abono.signum() <= 0 || abono.compareTo(saldoPendiente) > 0) {
            throw new IllegalArgumentException("El pago histórico no es válido para el saldo del préstamo.");
        }
        saldoPendiente = saldoPendiente.subtract(abono).setScale(2, RoundingMode.HALF_UP);
        if (estado != EstadoPrestamo.CANCELADO && saldoPendiente.signum() == 0) {
            estado = EstadoPrestamo.PAGADO;
        }
    }

    /** Restaura el saldo antes de reconstruirlo con el histórico de pagos. */
    public void reiniciarSaldo() {
        saldoPendiente = montoTotal;
        if (estado != EstadoPrestamo.CANCELADO) estado = EstadoPrestamo.PENDIENTE;
    }

    @Override
    public String toString() {
        return "Préstamo #" + id + " | Cliente: " + cliente.getNombre()
                + " | Empleado: " + empleado.getNombre() + " | Capital: $" + monto
                + " | Interés: " + interes + "% | Total: $" + montoTotal
                + " | Cuotas: " + cuotas + " de $" + calcularCuotaMensual()
                + " | Saldo: $" + saldoPendiente + " | Estado: " + estado
                + " | Vence: " + fechaVencimiento;
    }
}



