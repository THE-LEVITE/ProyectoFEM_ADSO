-- ==========================================
-- 1. CREACIÓN DE TABLAS
-- ==========================================

-- Tabla de Cargos
CREATE TABLE cargo (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

-- Tabla de Empleados
CREATE TABLE empleado (
    id SERIAL PRIMARY KEY,
    documento VARCHAR(15) NOT NULL UNIQUE,
    nombres VARCHAR(60) NOT NULL,
    apellidos VARCHAR(60) NOT NULL,
    celular VARCHAR(15) NOT NULL UNIQUE,
    correo VARCHAR(80),
    direccion VARCHAR(120),
    fecha_nacimiento DATE NOT NULL,
    cargo_id INT NOT NULL,
    salario DECIMAL(12,2) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_empleado_cargo FOREIGN KEY (cargo_id) REFERENCES cargo(id)
);

-- Tabla de Tipos de Préstamo
CREATE TABLE tipo_prestamo (
    id_tipo SERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    monto_max DECIMAL(12,2) NOT NULL,
    plazo_max INT NOT NULL,
    tasa DECIMAL(5,2) NOT NULL
);

-- Tabla de Préstamos
CREATE TABLE prestamo (
    id SERIAL PRIMARY KEY,
    id_empleado INT NOT NULL,
    id_tipo INT NOT NULL,
    monto DECIMAL(12,2) NOT NULL,
    plazo_meses INT NOT NULL,
    tasa DECIMAL(5,2) NOT NULL,
    cuota_mensual DECIMAL(12,2) NOT NULL,
    descuenta_nomina BOOLEAN DEFAULT TRUE,
    estado VARCHAR(15) NOT NULL DEFAULT 'solicitado',
    fecha_solicitud DATE NOT NULL,
    CONSTRAINT fk_prestamo_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id),
    CONSTRAINT fk_prestamo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_prestamo(id_tipo)
);

-- Tabla de Afiliación
CREATE TABLE afiliacion (
    id SERIAL PRIMARY KEY,
    id_empleado INT NOT NULL UNIQUE,
    fecha_afiliacion DATE NOT NULL,
    aporte_mensual DECIMAL(12,2) NOT NULL,
    saldo_ahorro DECIMAL(12,2) NOT NULL DEFAULT 0,
    activa BOOLEAN DEFAULT TRUE,
    CONSTRAINT fk_afiliacion_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id)
);

-- Tabla de Plan de Pagos
CREATE TABLE plan_pago (
    id SERIAL PRIMARY KEY,
    id_prestamo INT NOT NULL,
    numero_cuota INT NOT NULL,
    fecha_pago DATE NOT NULL,
    cuota DECIMAL(12,2) NOT NULL,
    interes DECIMAL(12,2) NOT NULL,
    abono_capital DECIMAL(12,2) NOT NULL,
    saldo DECIMAL(12,2) NOT NULL,
    pagada BOOLEAN DEFAULT FALSE,
    CONSTRAINT fk_plan_prestamo FOREIGN KEY (id_prestamo) REFERENCES prestamo(id),
    UNIQUE (id_prestamo, numero_cuota)
);

-- Tabla de Firmas (OTP)
CREATE TABLE firma (
    id SERIAL PRIMARY KEY,
    doc_tipo VARCHAR(20) NOT NULL,
    referencia_id INT NOT NULL,
    firmante VARCHAR(15) NOT NULL,
    codigo_otp VARCHAR(6) NOT NULL,
    enviado_el TIMESTAMP NOT NULL,
    firmado_el TIMESTAMP,
    estado VARCHAR(12) NOT NULL DEFAULT 'pendiente',
    intentos INT DEFAULT 0
);

-- Tabla de Actualizaciones (JSONB)
CREATE TABLE actualizacion (
    id SERIAL PRIMARY KEY,
    id_empleado INT NOT NULL,
    datos_nuevos JSONB NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'pendiente',
    creada_el TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_actualizacion_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id)
);

-- Tabla de Descuentos de Nómina
CREATE TABLE descuento_nomina (
    id SERIAL PRIMARY KEY,
    id_empleado INT NOT NULL,
    periodo VARCHAR(7) NOT NULL,
    concepto VARCHAR(20) NOT NULL,
    monto DECIMAL(12,2) NOT NULL,
    id_prestamo INT,
    generado_el TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT fk_descuento_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id),
    CONSTRAINT fk_descuento_prestamo FOREIGN KEY (id_prestamo) REFERENCES prestamo(id)
);

-- ==========================================
-- 2. INSERCIÓN DE DATOS DE PRUEBA
-- ==========================================

-- 1. Cargos básicos
INSERT INTO cargo (nombre) VALUES 
('Desarrollador'),
('Gerente'),
('Auxiliar Contable');

-- 2. Tipos de préstamo (según el PDF del taller)
INSERT INTO tipo_prestamo (nombre, monto_max, plazo_max, tasa) VALUES 
('Vehiculo', 80000000, 60, 1.2),
('Libre Inversión', 20000000, 36, 1.8),
('Educativo', 15000000, 48, 0.9),
('Libranza', 10000000, 24, 1.5);

-- 3. Empleados de prueba
INSERT INTO empleado (documento, nombres, apellidos, celular, correo, direccion, fecha_nacimiento, cargo_id, salario) VALUES 
('10528780099', 'Kevinn', 'Avendaño', '3001112233', 'kevinn@test.com', 'Calle 1 # 2-3', '1995-05-15', 1, 3500000),
('10528745499', 'Ana', 'Gómez', '3002223344', 'ana@test.com', 'Calle 4 # 5-6', '1992-08-20', 2, 6500000),
('1858461377', 'Valeria', 'Roble', '305684125', 'vale@test.com', 'Carrera 7 # 8-9', '2006-07-10', 3, 1400000);

-- 4. Afiliaciones (Saldo inicial en 0)
INSERT INTO afiliacion (id_empleado, fecha_afiliacion, aporte_mensual, saldo_ahorro) VALUES 
(1, '2024-01-15', 150000, 0),
(2, '2024-01-20', 200000, 0),
(3, '2024-02-01', 100000, 0);