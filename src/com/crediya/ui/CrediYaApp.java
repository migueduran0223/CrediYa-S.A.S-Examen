package com.crediya.ui;

import com.crediya.config.ConfiguracionBD;
import com.crediya.model.Cliente;
import com.crediya.model.Empleado;
import com.crediya.model.EstadoPrestamo;
import com.crediya.model.Pago;
import com.crediya.model.Prestamo;
import com.crediya.repository.ClienteRepository;
import com.crediya.repository.CrediYaDatabase;
import com.crediya.repository.EmpleadoRepository;
import com.crediya.repository.PagoRepository;
import com.crediya.repository.PrestamoRepository;
import com.crediya.service.ReporteService;
import com.crediya.service.GeneradorReportes;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

/** Menú principal de consola para CrediYa. */
public class CrediYaApp {
    private static final Scanner teclado = new Scanner(System.in);
    private static final List<Empleado> empleados = new ArrayList<>();
    private static final List<Cliente> clientes = new ArrayList<>();
    private static final List<Prestamo> prestamos = new ArrayList<>();
    private static final List<Pago> pagos = new ArrayList<>();
    private static final EmpleadoRepository empleadoArchivos = new EmpleadoRepository();
    private static final ClienteRepository clienteArchivos = new ClienteRepository();
    private static final PrestamoRepository prestamoArchivos = new PrestamoRepository();
    private static final PagoRepository pagoArchivos = new PagoRepository();
    private static final ConfiguracionBD configuracionBD = new ConfiguracionBD();
    private static final CrediYaDatabase baseDatos = new CrediYaDatabase(configuracionBD);
    private static final ReporteService reportes = new ReporteService();
    private static final GeneradorReportes generadorReportes = new GeneradorReportes();
    private static int siguienteIdEmpleado = 1;
    private static int siguienteIdCliente = 1;
    private static int siguienteIdPrestamo = 1;
    private static int siguienteIdPago = 1;

    public static void main(String[] args) {
        if (!cargarDatos()) return;
        boolean continuar = true;
        System.out.println("=== Sistema de Cobros CrediYa ===");
        System.out.println(configuracionBD.estaConfigurada()
                ? "Persistencia activa: MySQL" : "Persistencia activa: archivos de texto");
        while (continuar) {
            System.out.println("\n1. Registrar empleado");
            System.out.println("2. Listar empleados");
            System.out.println("3. Registrar cliente");
            System.out.println("4. Listar clientes");
            System.out.println("5. Crear préstamo");
            System.out.println("6. Listar préstamos");
            System.out.println("7. Registrar pago");
            System.out.println("8. Ver histórico de pagos");
            System.out.println("9. Reportes de cartera");
            System.out.println("10. Consultar préstamos de un cliente");
            System.out.println("11. Cancelar préstamo pendiente");
            System.out.println("0. Salir");
            System.out.print("Elige una opción: ");
            switch (teclado.nextLine().trim()) {
                case "1": registrarEmpleado(); break;
                case "2": listarEmpleados(); break;
                case "3": registrarCliente(); break;
                case "4": listarClientes(); break;
                case "5": crearPrestamo(); break;
                case "6": listarPrestamos(); break;
                case "7": registrarPago(); break;
                case "8": listarPagos(); break;
                case "9": mostrarReportes(); break;
                case "10": consultarPrestamosCliente(); break;
                case "11": cancelarPrestamo(); break;
                case "0": continuar = false; break;
                default: System.out.println("Opción no válida. Intenta de nuevo.");
            }
        }
        System.out.println("Hasta luego.");
    }

    private static boolean cargarDatos() {
        boolean importarArchivos = false;
        try {
            if (configuracionBD.estaConfigurada()) {
                empleados.addAll(baseDatos.cargarEmpleados());
                clientes.addAll(baseDatos.cargarClientes());
                prestamos.addAll(baseDatos.cargarPrestamos(clientes, empleados));
                pagos.addAll(baseDatos.cargarPagos(prestamos));
                if (empleados.isEmpty() && clientes.isEmpty() && prestamos.isEmpty() && pagos.isEmpty()) {
                    cargarArchivos();
                    importarArchivos = true;
                }
            } else {
                cargarArchivos();
            }
            reconstruirSaldos();
            if (importarArchivos) baseDatos.guardarTodo(empleados, clientes, prestamos, pagos);
            siguienteIdEmpleado = empleados.stream().mapToInt(Empleado::getId).max().orElse(0) + 1;
            siguienteIdCliente = clientes.stream().mapToInt(Cliente::getId).max().orElse(0) + 1;
            siguienteIdPrestamo = prestamos.stream().mapToInt(Prestamo::getId).max().orElse(0) + 1;
            siguienteIdPago = pagos.stream().mapToInt(Pago::getId).max().orElse(0) + 1;
            return true;
        } catch (IOException | SQLException | IllegalArgumentException e) {
            System.out.println("No se pudieron cargar los datos: " + e.getMessage());
            System.out.println("Revisa los archivos, la base de datos y sus relaciones antes de continuar.");
            return false;
        }
    }

    private static void cargarArchivos() throws IOException {
        empleados.addAll(empleadoArchivos.cargarTodos());
        clientes.addAll(clienteArchivos.cargarTodos());
        prestamos.addAll(prestamoArchivos.cargarTodos(clientes, empleados));
        pagos.addAll(pagoArchivos.cargarTodos(prestamos));
    }

    /** Los pagos son el historial; con ellos se recalcula el saldo actual. */
    private static void reconstruirSaldos() {
        prestamos.forEach(Prestamo::reiniciarSaldo);
        for (Pago pago : pagos) pago.getPrestamo().reconstruirAbono(pago.getMonto());
    }

    private static void guardarDatos() throws IOException, SQLException {
        if (configuracionBD.estaConfigurada()) {
            baseDatos.guardarTodo(empleados, clientes, prestamos, pagos);
        } else {
            empleadoArchivos.guardarTodos(empleados);
            clienteArchivos.guardarTodos(clientes);
            pagoArchivos.guardarTodos(pagos);
            prestamoArchivos.guardarTodos(prestamos);
        }
    }

    private static boolean guardarConMensaje() {
        try {
            guardarDatos();
            return true;
        } catch (IOException | SQLException e) {
            System.out.println("No se pudieron guardar los cambios: " + e.getMessage());
            return false;
        }
    }

    private static void registrarEmpleado() {
        System.out.println("\n--- Registrar empleado ---");
        String nombre = leerTexto("Nombre: ");
        String documento = leerTexto("Documento: ");
        if (documentoExiste(documento)) { System.out.println("Ya existe una persona con ese documento."); return; }
        String correo = leerTexto("Correo: ");
        String rol = leerTexto("Rol: ");
        BigDecimal salario = leerDinero("Salario: ", false);
        Empleado e = new Empleado(siguienteIdEmpleado++, nombre, documento, correo, rol, salario);
        empleados.add(e);
        if (guardarConMensaje()) System.out.println("Empleado guardado.");
        else { empleados.remove(e); siguienteIdEmpleado--; }
    }

    private static void listarEmpleados() {
        System.out.println("\n--- Empleados ---");
        if (empleados.isEmpty()) { System.out.println("Todavía no hay empleados registrados."); return; }
        empleados.forEach(System.out::println);
    }

    private static void registrarCliente() {
        System.out.println("\n--- Registrar cliente ---");
        String nombre = leerTexto("Nombre: ");
        String documento = leerTexto("Documento: ");
        if (documentoExiste(documento)) { System.out.println("Ya existe una persona con ese documento."); return; }
        String correo = leerTexto("Correo: ");
        String telefono = leerTexto("Teléfono: ");
        Cliente c = new Cliente(siguienteIdCliente++, nombre, documento, correo, telefono);
        clientes.add(c);
        if (guardarConMensaje()) System.out.println("Cliente guardado.");
        else { clientes.remove(c); siguienteIdCliente--; }
    }

    private static boolean documentoExiste(String documento) {
        return empleados.stream().anyMatch(e -> e.getDocumento().equalsIgnoreCase(documento))
                || clientes.stream().anyMatch(c -> c.getDocumento().equalsIgnoreCase(documento));
    }

    private static void listarClientes() {
        System.out.println("\n--- Clientes ---");
        if (clientes.isEmpty()) { System.out.println("Todavía no hay clientes registrados."); return; }
        clientes.forEach(System.out::println);
    }

    private static void consultarPrestamosCliente() {
        System.out.println("\n--- Préstamos asociados a un cliente ---");
        if (clientes.isEmpty()) {
            System.out.println("Todavía no hay clientes registrados.");
            return;
        }
        clientes.forEach(System.out::println);
        Cliente cliente = buscarCliente(leerEnteroPositivo("ID del cliente: "));
        if (cliente == null) {
            System.out.println("No existe ese cliente.");
            return;
        }
        List<Prestamo> asociados = prestamos.stream()
                .filter(prestamo -> prestamo.getCliente().getId() == cliente.getId())
                .collect(java.util.stream.Collectors.toList());
        if (asociados.isEmpty()) {
            System.out.println("El cliente no tiene préstamos registrados.");
            return;
        }
        System.out.println("Préstamos de " + cliente.getNombre() + ":");
        asociados.forEach(System.out::println);
    }
    private static void crearPrestamo() {
        System.out.println("\n--- Crear préstamo ---");
        if (clientes.isEmpty() || empleados.isEmpty()) {
            System.out.println("Primero registra al menos un cliente y un empleado."); return;
        }
        System.out.println("Clientes disponibles:"); clientes.forEach(System.out::println);
        Cliente cliente = buscarCliente(leerEnteroPositivo("ID del cliente: "));
        if (cliente == null) { System.out.println("No existe ese cliente."); return; }
        System.out.println("Empleados disponibles:"); empleados.forEach(System.out::println);
        Empleado empleado = buscarEmpleado(leerEnteroPositivo("ID del empleado que registra: "));
        if (empleado == null) { System.out.println("No existe ese empleado."); return; }
        BigDecimal monto = leerDinero("Capital del préstamo: ", true);
        BigDecimal interes = leerDinero("Interés total en porcentaje (ejemplo 10): ", false);
        int cuotas = leerEnteroPositivo("Número de cuotas mensuales: ");
        LocalDate fecha = leerFechaInicio();
        Prestamo p = new Prestamo(siguienteIdPrestamo++, cliente, empleado, monto, interes, cuotas, fecha);
        prestamos.add(p);
        if (guardarConMensaje()) { System.out.println("Préstamo guardado:"); System.out.println(p); }
        else { prestamos.remove(p); siguienteIdPrestamo--; }
    }

    private static Cliente buscarCliente(int id) {
        return clientes.stream().filter(c -> c.getId() == id).findFirst().orElse(null);
    }
    private static Empleado buscarEmpleado(int id) {
        return empleados.stream().filter(e -> e.getId() == id).findFirst().orElse(null);
    }
    private static Prestamo buscarPrestamo(int id) {
        return prestamos.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }

    private static void listarPrestamos() {
        System.out.println("\n--- Préstamos ---");
        if (prestamos.isEmpty()) { System.out.println("Todavía no hay préstamos registrados."); return; }
        prestamos.forEach(System.out::println);
    }

    private static void registrarPago() {
        System.out.println("\n--- Registrar pago ---");
        List<Prestamo> activos = reportes.prestamosActivos(prestamos);
        if (activos.isEmpty()) { System.out.println("No hay préstamos pendientes de pago."); return; }
        activos.forEach(System.out::println);
        Prestamo prestamo = buscarPrestamo(leerEnteroPositivo("ID del préstamo: "));
        if (prestamo == null || prestamo.getSaldoPendiente().signum() == 0) {
            System.out.println("El préstamo no existe o ya está pagado."); return;
        }
        System.out.println("Saldo pendiente: $" + prestamo.getSaldoPendiente());
        BigDecimal monto = leerDinero("Valor del abono: ", true);
        if (monto.compareTo(prestamo.getSaldoPendiente()) > 0) {
            System.out.println("El abono no puede superar el saldo pendiente."); return;
        }
        prestamo.registrarAbono(monto);
        Pago pago = new Pago(siguienteIdPago++, prestamo, LocalDate.now(), monto);
        pagos.add(pago);
        if (guardarConMensaje()) {
            System.out.println("Pago guardado. Saldo actualizado: $" + prestamo.getSaldoPendiente());
            if (prestamo.getSaldoPendiente().signum() == 0) System.out.println("El préstamo quedó PAGADO.");
        } else {
            pagos.remove(pago);
            siguienteIdPago--;
            reconstruirSaldos();

        }
    }

    private static void listarPagos() {
        System.out.println("\n--- Histórico de pagos ---");
        if (pagos.isEmpty()) { System.out.println("Todavía no hay pagos registrados."); return; }
        pagos.forEach(System.out::println);
    }

    private static void mostrarReportes() {
        LocalDate hoy = LocalDate.now();
        System.out.println("\n--- Generar reportes (" + hoy + ") ---");
        System.out.println("1. Reporte general");
        System.out.println("2. Clientes morosos");
        System.out.println("3. Resumen estadístico");
        System.out.println("4. Generar todos");
        System.out.println("0. Volver al menú");
        System.out.print("Elige una opción: ");
        String opcion = teclado.nextLine().trim();
        if ("0".equals(opcion)) return;
        String[] tipos;
        switch (opcion) {
            case "1": tipos = new String[] {"general"}; break;
            case "2": tipos = new String[] {"morosos"}; break;
            case "3": tipos = new String[] {"estadistico"}; break;
            case "4": tipos = new String[] {"general", "morosos", "estadistico"}; break;
            default: System.out.println("Opción de reporte no válida."); return;
        }
        for (String tipo : tipos) {
            try {
                String contenido = generadorReportes.generar(tipo, prestamos, pagos, hoy);
                System.out.println("\n" + contenido);
                generadorReportes.registrarEnArchivo(contenido);
                System.out.println("Reporte agregado a reportes.txt.");
            } catch (IllegalArgumentException e) {
                System.out.println("No se pudo generar el reporte: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("El reporte se mostró, pero no se pudo guardar: " + e.getMessage());
            }
        }
    }

    private static void cancelarPrestamo() {
        System.out.println("\n--- Cancelar préstamo pendiente ---");
        List<Prestamo> cancelables = prestamos.stream()
                .filter(p -> p.getEstado() == EstadoPrestamo.PENDIENTE)
                .filter(p -> p.getSaldoPendiente().signum() > 0)
                .collect(Collectors.toList());
        if (cancelables.isEmpty()) {
            System.out.println("No hay préstamos pendientes que se puedan cancelar.");
            return;
        }
        cancelables.forEach(System.out::println);
        Prestamo prestamo = buscarPrestamo(leerEnteroPositivo("ID del préstamo que deseas cancelar: "));
        if (prestamo == null || !cancelables.contains(prestamo)) {
            System.out.println("El préstamo no existe o no está pendiente.");
            return;
        }
        System.out.println("La cancelación conservará el saldo como dato histórico, pero detendrá su cobro.");
        System.out.print("¿Confirmas la cancelación? (S/N): ");
        if (!"S".equalsIgnoreCase(teclado.nextLine().trim())) {
            System.out.println("No se realizaron cambios.");
            return;
        }
        prestamo.cancelar();
        if (guardarConMensaje()) System.out.println("Préstamo cancelado y guardado.");
        else prestamo.restaurarPendiente();
    }

    private static String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String valor = teclado.nextLine().trim();
            if (valor.isEmpty()) System.out.println("Este dato no puede quedar vacío.");
            else if (valor.contains("|")) System.out.println("No uses el carácter | en este dato.");
            else return valor;
        }
    }

    private static BigDecimal leerDinero(String mensaje, boolean debeSerPositivo) {
        while (true) {
            System.out.print(mensaje);
            try {
                BigDecimal valor = new BigDecimal(teclado.nextLine().trim().replace(',', '.'));
                if (valor.signum() < 0 || (debeSerPositivo && valor.signum() == 0))
                    System.out.println(debeSerPositivo ? "El valor debe ser mayor que cero." : "El valor no puede ser negativo.");
                else return valor;
            } catch (NumberFormatException e) { System.out.println("Escribe un número, por ejemplo 1500000 o 10.5."); }
        }
    }

    private static int leerEnteroPositivo(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            try {
                int valor = Integer.parseInt(teclado.nextLine().trim());
                if (valor > 0) return valor;
            } catch (NumberFormatException e) { /* Se muestra el mensaje común debajo. */ }
            System.out.println("Escribe un número entero mayor que cero.");
        }
    }

    private static LocalDate leerFechaInicio() {
        while (true) {
            System.out.print("Fecha de inicio (AAAA-MM-DD, Enter para hoy): ");
            String texto = teclado.nextLine().trim();
            if (texto.isEmpty()) return LocalDate.now();
            try { return LocalDate.parse(texto); }
            catch (DateTimeParseException e) { System.out.println("Fecha inválida. Usa AAAA-MM-DD, por ejemplo 2026-12-11."); }
        }
    }
}




