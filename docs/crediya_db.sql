CREATE DATABASE IF NOT EXISTS crediya_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE crediya_db;

CREATE TABLE IF NOT EXISTS empleados (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  rol VARCHAR(30) NOT NULL,
  correo VARCHAR(80) NOT NULL,
  salario DECIMAL(10,2) NOT NULL,
  CONSTRAINT chk_empleados_salario CHECK (salario >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clientes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  correo VARCHAR(80) NOT NULL,
  telefono VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS prestamos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id INT NOT NULL,
  empleado_id INT NOT NULL,
  monto DECIMAL(12,2) NOT NULL,
  interes DECIMAL(5,2) NOT NULL,
  cuotas INT NOT NULL,
  monto_total DECIMAL(12,2) NOT NULL,
  saldo_pendiente DECIMAL(12,2) NOT NULL,
  fecha_inicio DATE NOT NULL,
  fecha_vencimiento DATE NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  CONSTRAINT chk_prestamo_monto CHECK (monto > 0),
  CONSTRAINT chk_prestamo_interes CHECK (interes >= 0),
  CONSTRAINT chk_prestamo_cuotas CHECK (cuotas > 0),
  CONSTRAINT chk_prestamo_saldo CHECK (saldo_pendiente >= 0 AND saldo_pendiente <= monto_total),
  CONSTRAINT chk_prestamo_estado CHECK (estado IN ('PENDIENTE','PAGADO','CANCELADO')),
  CONSTRAINT fk_prestamo_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
  CONSTRAINT fk_prestamo_empleado FOREIGN KEY (empleado_id) REFERENCES empleados(id),
  INDEX idx_prestamo_estado_vencimiento (estado, fecha_vencimiento)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  prestamo_id INT NOT NULL,
  fecha_pago DATE NOT NULL,
  monto DECIMAL(12,2) NOT NULL,
  CONSTRAINT chk_pago_monto CHECK (monto > 0),
  CONSTRAINT fk_pago_prestamo FOREIGN KEY (prestamo_id) REFERENCES prestamos(id),
  INDEX idx_pago_prestamo_fecha (prestamo_id, fecha_pago)
) ENGINE=InnoDB;
