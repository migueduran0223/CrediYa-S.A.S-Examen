# Diagrama de clases CrediYa

```mermaid
classDiagram
    class Persona {
        <<abstract>>
        -int id
        -String nombre
        -String documento
        -String correo
    }
    class Empleado {
        -String rol
        -BigDecimal salario
    }
    class Cliente {
        -String telefono
    }
    class Prestamo {
        -BigDecimal monto
        -BigDecimal interes
        -int cuotas
        -LocalDate fechaInicio
        -LocalDate fechaVencimiento
        -BigDecimal montoTotal
        -BigDecimal saldoPendiente
        -EstadoPrestamo estado
        +calcularCuotaMensual() BigDecimal
        +registrarAbono(BigDecimal) void
    }
    class Pago {
        -LocalDate fechaPago
        -BigDecimal monto
    }
    class EstadoPrestamo {
        <<enumeration>>
        PENDIENTE
        PAGADO
        CANCELADO
    }
    class CrediYaApp
    class ReporteService
    class GeneradorReportes
    class FactoryReport
    class Reporte {
        <<interface>>
        +generar(List~Prestamo~, List~Pago~, LocalDate) String
    }
    class ReporteGeneral
    class ReporteMorosos
    class ReporteEstadistico
    class EmpleadoRepository
    class ClienteRepository
    class PrestamoRepository
    class PagoRepository
    class CrediYaDatabase
    class ConfiguracionBD

    Persona <|-- Empleado
    Persona <|-- Cliente
    Cliente "1" <-- "0..*" Prestamo : pertenece a
    Empleado "1" <-- "0..*" Prestamo : registra
    Prestamo "1" <-- "0..*" Pago : recibe
    Prestamo --> EstadoPrestamo
    CrediYaApp --> ReporteService
    CrediYaApp --> GeneradorReportes
    GeneradorReportes --> FactoryReport
    FactoryReport ..> ReporteGeneral : crea
    FactoryReport ..> ReporteMorosos : crea
    FactoryReport ..> ReporteEstadistico : crea
    Reporte <|.. ReporteGeneral
    Reporte <|.. ReporteMorosos
    Reporte <|.. ReporteEstadistico
    CrediYaApp --> EmpleadoRepository
    CrediYaApp --> ClienteRepository
    CrediYaApp --> PrestamoRepository
    CrediYaApp --> PagoRepository
    CrediYaApp --> CrediYaDatabase
    CrediYaDatabase --> ConfiguracionBD
```
