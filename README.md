# Sistema de Cobros CrediYa

Aplicación de consola en Java para administrar empleados, clientes, préstamos, pagos e informes de cartera. El código está organizado por paquetes y usa herencia, encapsulamiento, colecciones, archivos, JDBC, lambdas y Stream API.

## Qué incluye

- Registro y consulta de empleados y clientes, con documento único entre ambos tipos.
- Consulta de préstamos asociados a cada cliente.
- Préstamos asociados a un cliente y al empleado que los registra.
- Cálculo del monto total, cuota mensual y fecha de vencimiento.
- Registro de abonos, histórico de pagos y actualización del saldo y estado.
- Reporte general de préstamos activos, vencidos y cancelados, con totales de capital, pagos y saldos.
- Identificación de clientes morosos y resumen estadístico calculados con Stream API.
- Selección de reportes mediante el patrón Factory y registro de cada resultado en `reportes.txt`.
- Persistencia local en archivos de texto o persistencia en MySQL con JDBC.
- Diagrama de clases en `docs/uml.md` y script de base de datos en `docs/crediya_db.sql`.

## Reglas de cálculo del proyecto

Para mantener el ejercicio sencillo, el interés ingresado se interpreta como un porcentaje aplicado una sola vez sobre el capital. Por ejemplo, $1.000.000 con 10% genera un total de $1.100.000. El total se divide entre el número de cuotas. La fecha de vencimiento se calcula sumando el número de cuotas en meses a la fecha de inicio. Un préstamo se considera vencido cuando su fecha de vencimiento ya pasó y conserva saldo pendiente.

En los reportes, “activo” significa pendiente y aún no vencido; “vencido” significa pendiente, con saldo mayor que cero y fecha límite anterior al día de consulta. Los préstamos pagados no cuentan como morosos aunque su fecha histórica ya haya pasado. Cancelar detiene los cobros, conserva el saldo como dato histórico y no borra pagos anteriores. Por eso el reporte general presenta el saldo pendiente incluyendo cancelados y, además, el saldo pendiente no cancelado.

Los datos de `data/*.txt` son ejemplos ficticios para recorrer el menú. Puedes editarlos o borrarlos antes de registrar tus propios datos. Los archivos usan `|` como separador, por eso el menú no admite ese carácter en campos de texto.

## Requisitos

- JDK 8 o superior.
- Apache Maven 3.8 o superior.
- Opcional: MySQL Server 8.0.16 o superior si usarás JDBC (por las restricciones `CHECK` del SQL).

## Compilar y ejecutar

Abre PowerShell en la carpeta del proyecto y ejecuta:

```powershell
mvn clean package -DskipTests
java -jar target/crediya-1.0.0.jar
```

La primera orden descarga las dependencias Maven y crea un JAR ejecutable. Sin variables de conexión configuradas, la aplicación usa los archivos de la carpeta `data`.

## Usar MySQL

1. Abre MySQL Workbench o una consola MySQL.
2. Ejecuta el script `docs/crediya_db.sql` para crear `crediya_db` y sus tablas.
3. En la misma ventana de PowerShell configura las variables de conexión. Cambia usuario y contraseña por los que tengas en MySQL:

```powershell
$env:CREDIYA_DB_URL = "jdbc:mysql://localhost:3306/crediya_db?serverTimezone=UTC"
$env:CREDIYA_DB_USER = "root"
$env:CREDIYA_DB_PASSWORD = "TU_CONTRASENA"
java -jar target/crediya-1.0.0.jar
```

Cuando `CREDIYA_DB_URL` está configurada, MySQL es el origen y destino de los datos. Si todas las tablas están vacías, la aplicación importa los archivos de `data` una vez al iniciar. Después guarda los cambios en MySQL. Si no hay una URL configurada, trabaja con archivos.

Si ya habías creado la base de datos con una versión previa de este proyecto, actualiza la restricción de estado una sola vez en MySQL:

```sql
ALTER TABLE prestamos DROP CHECK chk_prestamo_estado;
ALTER TABLE prestamos ADD CONSTRAINT chk_prestamo_estado
  CHECK (estado IN ('PENDIENTE', 'PAGADO', 'CANCELADO'));
```

No escribas la contraseña directamente en el código ni la subas al repositorio. Las variables configuradas en PowerShell duran solo en esa ventana.

## Archivos de datos

- `data/empleados.txt`: id, nombre, documento, correo, rol y salario.
- `data/clientes.txt`: id, nombre, documento, correo y teléfono.
- `data/prestamos.txt`: identificadores asociados, capital, interés, cuotas, total, saldo, fechas y estado.
- `data/pagos.txt`: id del pago, id del préstamo, fecha y monto.

El histórico de pagos se usa para reconstruir el saldo pendiente cuando se vuelve a abrir el programa.

## Estructura del código

- `src/com/crediya/model`: entidades, estado de préstamo y reglas de cálculo.
- `src/com/crediya/ui`: menú de consola.
- `src/com/crediya/service`: reportes con Stream API, patrón Factory y escritura en archivo.
- `src/com/crediya/repository`: persistencia local y SQL con JDBC.
- `src/com/crediya/config`: lectura segura de configuración JDBC desde variables de entorno.
- `docs`: SQL y diagrama UML.
- `data`: archivos de ejemplo para persistencia local.

## Ejemplo de uso

1. Ejecuta la aplicación y elige `1` o `3` para registrar empleados o clientes.
2. Elige `5. Crear préstamo`, selecciona los identificadores y digita capital, porcentaje, cuotas y fecha.
3. Usa `6. Listar préstamos` para consultar monto total, cuota, saldo y vencimiento.
4. Elige `7. Registrar pago` para registrar un abono. Un pago igual al saldo cambia el estado a `PAGADO`.
5. Elige `10. Consultar préstamos de un cliente` para ver solo sus préstamos.
6. Usa `8. Ver histórico de pagos` y `9. Reportes de cartera` para consultar los informes. Elige `4` para generar todos y guardarlos en `reportes.txt`.
7. Usa `11. Cancelar préstamo pendiente` para registrar una cancelación. El programa pide confirmación antes de guardar el estado.

## Reportes

`GeneradorReportes` recibe las listas de préstamos y pagos cargadas al iniciar la aplicación. `FactoryReport` elige `ReporteGeneral`, `ReporteMorosos` o `ReporteEstadistico` según el tipo solicitado. Las sumas, filtros, conteos y promedios se calculan con Stream API. No se hace un JOIN JDBC porque el programa ya tiene los objetos cargados en memoria.

El archivo `reportes.txt` se crea al generar el primer informe y acumula cada ejecución. Para guardar una copia de los reportes de ejemplo, inicia el programa y selecciona `9. Reportes de cartera` → `4. Generar todos`.

## Repositorio GitHub

El proyecto queda listo para versionar. Para crear un repositorio local y publicarlo desde GitHub CLI:

```powershell
git init
git add .
git commit -m "Completa sistema de cartera CrediYa"
gh repo create CrediYa-S.A.S --public --source=. --remote=origin --push
```

El comando crea el repositorio como público para que el docente pueda consultarlo. Los registros incluidos son ficticios.

## Dependencias

El driver oficial MySQL Connector/J se administra con Maven (`com.mysql:mysql-connector-j`). Para las versiones y compatibilidad vigentes, consulta la [guía oficial de Connector/J](https://dev.mysql.com/doc/connector-j/en/) y su [configuración Maven](https://dev.mysql.com/doc/connector-j/en/connector-j-installing-maven.html).



