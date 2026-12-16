package com.crediya.service;

import java.util.Locale;

/** Factory que selecciona una estrategia concreta de reporte por nombre. */
public final class FactoryReport {
    private FactoryReport() { }

    public static Reporte crear(String tipo) {
        if (tipo == null) throw new IllegalArgumentException("Debes indicar el tipo de reporte.");
        switch (tipo.trim().toLowerCase(Locale.ROOT)) {
            case "general": return new ReporteGeneral();
            case "morosos": return new ReporteMorosos();
            case "estadistico":
            case "estadístico": return new ReporteEstadistico();
            default: throw new IllegalArgumentException("Tipo de reporte desconocido: " + tipo);
        }
    }
}
