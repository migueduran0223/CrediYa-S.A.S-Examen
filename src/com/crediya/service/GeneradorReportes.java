package com.crediya.service;

import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

/** Coordina la creación y el registro de reportes en reportes.txt. */
public class GeneradorReportes {
    private final Path archivo;

    public GeneradorReportes() {
        this(Paths.get("reportes.txt"));
    }

    public GeneradorReportes(Path archivo) {
        if (archivo == null) throw new IllegalArgumentException("La ruta del archivo es obligatoria.");
        this.archivo = archivo;
    }

    public String generar(String tipo, List<Prestamo> prestamos, List<Pago> pagos,
                          LocalDate fechaConsulta) {
        return FactoryReport.crear(tipo).generar(prestamos, pagos, fechaConsulta);
    }

    /** Agrega el resultado al archivo usando I/O clásico y cierre seguro de recursos. */
    public void registrarEnArchivo(String contenido) throws IOException {
        try (PrintWriter salida = new PrintWriter(new BufferedWriter(
                new FileWriter(archivo.toFile(), true)))) {
            salida.println("----------------------------------------");
            salida.println("Generado: " + LocalDate.now());
            salida.println(contenido);
            salida.flush();
            if (salida.checkError()) {
                throw new IOException("No se pudo escribir el reporte en " + archivo.toAbsolutePath());
            }
        }
    }
}
