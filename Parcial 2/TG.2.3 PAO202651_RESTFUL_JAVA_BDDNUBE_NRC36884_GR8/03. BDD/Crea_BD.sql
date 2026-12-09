/*
Empresa        :  EurekaBank
Software       :  Sistema de Cuentas de Ahorro
DBMS           :  MySQL Server
Base de Datos  :  eurekabank_tg23
Script         :  Crea la Base de Datos
Responsable    :  Ing. Eric Gustavo Coronel Castillo
Email          :  gcoronelc@gmail.com
Sitio Web      :  http://www.desarrollasoftware.com
Blog           :  http://gcoronelc.blogspot.com
*/

-- =============================================
-- Creación de la Base de Datos
-- =============================================

DROP DATABASE IF EXISTS eurekabank_tg23;

CREATE DATABASE eurekabank_tg23;


-- =============================================
-- Seleccionar la Base de Datos
-- =============================================

USE eurekabank_tg23;
SET NAMES 'utf8';


-- =============================================
-- Creación de los Objetos de la Base de Datos
-- =============================================


CREATE TABLE tipomovimiento (
	chr_tipocodigo       CHAR(3) NOT NULL,
	vch_tipodescripcion  VARCHAR(40) NOT NULL,
	vch_tipoaccion       VARCHAR(10) NOT NULL,
	vch_tipoestado       VARCHAR(15) DEFAULT 'ACTIVO' NOT NULL,
	CONSTRAINT PK_tipomovimiento
		PRIMARY KEY (chr_tipocodigo),
	CONSTRAINT chk_tipomovimiento_vch_tipoaccion
		CHECK (vch_tipoaccion IN ('INGRESO', 'SALIDA')),
	CONSTRAINT chk_tipomovimiento_vch_tipoestado
		CHECK (vch_tipoestado IN ('ACTIVO', 'ANULADO', 'CANCELADO'))
) ENGINE = INNODB ;


CREATE TABLE sucursal (
	chr_sucucodigo       CHAR(3) NOT NULL,
	vch_sucunombre       VARCHAR(50) NOT NULL,
	vch_sucuciudad       VARCHAR(30) NOT NULL,
	vch_sucudireccion    VARCHAR(50) NULL,
	int_sucucontcuenta   INTEGER NOT NULL,
	CONSTRAINT PK_sucursal
		PRIMARY KEY (chr_sucucodigo)
) ENGINE = INNODB ;


CREATE TABLE empleado (
	chr_emplcodigo       CHAR(4) NOT NULL,
	vch_emplpaterno      VARCHAR(25) NOT NULL,
	vch_emplmaterno      VARCHAR(25) NOT NULL,
	vch_emplnombre       VARCHAR(30) NOT NULL,
	vch_emplciudad       VARCHAR(30) NOT NULL,
	vch_empldireccion    VARCHAR(50) NULL,
	CONSTRAINT PK_empleado PRIMARY KEY (chr_emplcodigo)
) ENGINE = INNODB ;


CREATE TABLE usuario (
	chr_emplcodigo       CHAR(4) NOT NULL,
	vch_emplusuario      VARCHAR(20) NOT NULL,
	vch_emplclave        VARCHAR(50) NOT NULL,
	vch_emplestado       VARCHAR(15) NULL DEFAULT 'ACTIVO'
	                     CHECK ( vch_emplestado IN ('ACTIVO', 'ANULADO', 'CANCELADO') ),
	CONSTRAINT PK_Usuario PRIMARY KEY (chr_emplcodigo),
	CONSTRAINT U_Usuario_vch_emplusuario UNIQUE (vch_emplusuario),
	FOREIGN KEY FK_Usuario_Empleado (chr_emplcodigo) REFERENCES empleado (chr_emplcodigo)
) ENGINE = INNODB ;


CREATE TABLE modulo (
	int_moducodigo       INTEGER NOT NULL,
	vch_modunombre       VARCHAR(50) NULL,
	vch_moduestado       VARCHAR(15) NOT NULL 
						           DEFAULT 'ACTIVO' 
		                   CHECK ( vch_moduestado IN ('ACTIVO', 'ANULADO', 'CANCELADO') ),
	CONSTRAINT PK_Modulo PRIMARY KEY (int_moducodigo)
) ENGINE = INNODB ;


CREATE TABLE permiso (
	chr_emplcodigo       CHAR(4) NOT NULL,
	int_moducodigo       INTEGER NOT NULL,
	vch_permestado       VARCHAR(15) NOT NULL 
	                     DEFAULT 'ACTIVO' 
						           CHECK ( vch_permestado IN ('ACTIVO', 'ANULADO', 'CANCELADO') ),
	CONSTRAINT PK_Permiso PRIMARY KEY (chr_emplcodigo,int_moducodigo),
	FOREIGN KEY FK_Permiso_Modulo (int_moducodigo) REFERENCES modulo (int_moducodigo),
	FOREIGN KEY FK_Permiso_Usuario (chr_emplcodigo) REFERENCES usuario (chr_emplcodigo)
) ENGINE = INNODB ;


CREATE TABLE logsession ( 
	ID                 INT NOT NULL AUTO_INCREMENT, 
	chr_emplcodigo     CHAR(4) NOT NULL, 
	fec_ingreso        DATETIME NOT NULL, 
	fec_salida         DATETIME NULL, 
	ip                 VARCHAR(20) NOT NULL DEFAULT 'NONE', 
  hostname           VARCHAR(100) NOT NULL DEFAULT 'NONE', 
	CONSTRAINT PK_LOG_SESSION PRIMARY KEY (ID), 
	CONSTRAINT fk_log_session_empleado 
		FOREIGN KEY (chr_emplcodigo) 
		REFERENCES empleado (chr_emplcodigo) 
		ON DELETE RESTRICT 
		ON UPDATE RESTRICT 
) ENGINE = INNODB ;


CREATE TABLE asignado (
	chr_asigcodigo       CHAR(6) NOT NULL,
	chr_sucucodigo       CHAR(3) NOT NULL,
	chr_emplcodigo       CHAR(4) NOT NULL,
	dtt_asigfechaalta    DATE NOT NULL,
	dtt_asigfechabaja    DATE NULL,
	CONSTRAINT PK_asignado
		PRIMARY KEY (chr_asigcodigo),
	KEY idx_asignado01 (chr_emplcodigo),
	CONSTRAINT fk_asignado_empleado
		FOREIGN KEY (chr_emplcodigo)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT,
	KEY idx_asignado02 (chr_sucucodigo),
	CONSTRAINT fk_asignado_sucursal
		FOREIGN KEY (chr_sucucodigo)
		REFERENCES sucursal (chr_sucucodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT
) ENGINE = INNODB;

CREATE TABLE cliente (
	chr_cliecodigo       CHAR(5) NOT NULL,
	vch_cliepaterno      VARCHAR(25) NOT NULL,
	vch_cliematerno      VARCHAR(25) NOT NULL,
	vch_clienombre       VARCHAR(30) NOT NULL,
	chr_cliedni          CHAR(8) NOT NULL,
	vch_clieciudad       VARCHAR(30) NOT NULL,
	vch_cliedireccion    VARCHAR(50) NOT NULL,
	vch_clietelefono     VARCHAR(20) NULL,
	vch_clieemail        VARCHAR(50) NULL,
	CONSTRAINT PK_cliente
		PRIMARY KEY (chr_cliecodigo)
) ENGINE = INNODB ;

CREATE TABLE moneda (
	chr_monecodigo       CHAR(2) NOT NULL,
	vch_monedescripcion  VARCHAR(20) NOT NULL,
	CONSTRAINT PK_moneda
		PRIMARY KEY (chr_monecodigo)
) ENGINE = INNODB ;

CREATE TABLE cuenta (
	chr_cuencodigo       CHAR(8) NOT NULL,
	chr_monecodigo       CHAR(2) NOT NULL,
	chr_sucucodigo       CHAR(3) NOT NULL,
	chr_emplcreacuenta   CHAR(4) NOT NULL,
	chr_cliecodigo       CHAR(5) NOT NULL,
	dec_cuensaldo        DECIMAL(12,2) NOT NULL,
	dtt_cuenfechacreacion DATE NOT NULL,
	vch_cuenestado       VARCHAR(15) DEFAULT 'ACTIVO' NOT NULL,
	int_cuencontmov      INTEGER NOT NULL,
	chr_cuenclave        CHAR(6) NOT NULL,
	CONSTRAINT chk_cuenta_chr_cuenestado
		CHECK (vch_cuenestado IN ('ACTIVO', 'ANULADO', 'CANCELADO')),
	CONSTRAINT PK_cuenta
		PRIMARY KEY (chr_cuencodigo),
	KEY idx_cuenta01 (chr_cliecodigo),
	CONSTRAINT fk_cuenta_cliente
		FOREIGN KEY (chr_cliecodigo)
		REFERENCES cliente (chr_cliecodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT,
	KEY idx_cuenta02 (chr_emplcreacuenta),
	CONSTRAINT fk_cuente_empleado
		FOREIGN KEY (chr_emplcreacuenta)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT,
	KEY idx_cuenta03 (chr_sucucodigo),
	CONSTRAINT fk_cuenta_sucursal
		FOREIGN KEY (chr_sucucodigo)
		REFERENCES sucursal (chr_sucucodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT,
	KEY idx_cuenta04 (chr_monecodigo),
	CONSTRAINT fk_cuenta_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT
) ENGINE = INNODB ;

CREATE TABLE movimiento (
	chr_cuencodigo       CHAR(8) NOT NULL,
	int_movinumero       INTEGER NOT NULL,
	dtt_movifecha        DATE NOT NULL,
	chr_emplcodigo       CHAR(4) NOT NULL,
	chr_tipocodigo       CHAR(3) NOT NULL,
	dec_moviimporte      DECIMAL(12,2) NOT NULL,
	chr_cuenreferencia   CHAR(8) NULL,
	CONSTRAINT chk_movimiento_importe4
		CHECK (dec_moviimporte >= 0.0),
	CONSTRAINT PK_movimiento
		PRIMARY KEY (chr_cuencodigo, int_movinumero),
	KEY idx_movimiento01 (chr_tipocodigo),
	CONSTRAINT fk_movimiento_tipomovimiento
		FOREIGN KEY (chr_tipocodigo)
		REFERENCES tipomovimiento (chr_tipocodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT,
	KEY idx_movimiento02 (chr_emplcodigo),
	CONSTRAINT fk_movimiento_empleado
		FOREIGN KEY (chr_emplcodigo)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT,
	KEY idx_movimiento03 (chr_cuencodigo),
	CONSTRAINT fk_movimiento_cuenta
		FOREIGN KEY (chr_cuencodigo)
		REFERENCES cuenta (chr_cuencodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT
) ENGINE = INNODB ;

CREATE TABLE parametro (
	chr_paracodigo       CHAR(3) NOT NULL,
	vch_paradescripcion  VARCHAR(50) NOT NULL,
	vch_paravalor        VARCHAR(70) NOT NULL,
	vch_paraestado       VARCHAR(15) DEFAULT 'ACTIVO' NOT NULL,
	CONSTRAINT chk_parametro_vch_paraestado
		CHECK (vch_paraestado IN ('ACTIVO', 'ANULADO', 'CANCELADO')),
	CONSTRAINT PK_parametro
		PRIMARY KEY (chr_paracodigo)
) ENGINE = INNODB ;

CREATE TABLE interesmensual (
	chr_monecodigo       CHAR(2) NOT NULL,
	dec_inteimporte      DECIMAL(12,2) NOT NULL,
	CONSTRAINT PK_interesmensual
		PRIMARY KEY (chr_monecodigo),
	KEY idx_interesmensual01 (chr_monecodigo),
	CONSTRAINT fk_interesmensual_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT
) ENGINE = INNODB ;

CREATE TABLE costomovimiento (
	chr_monecodigo       CHAR(2) NOT NULL,
	dec_costimporte      DECIMAL(12,2) NOT NULL,
	CONSTRAINT PK_costomovimiento
		PRIMARY KEY (chr_monecodigo),
	KEY idx_costomovimiento (chr_monecodigo),
	CONSTRAINT fk_costomovimiento_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT
) ENGINE = INNODB ;

CREATE TABLE cargomantenimiento (
	chr_monecodigo       CHAR(2) NOT NULL,
	dec_cargMontoMaximo  DECIMAL(12,2) NOT NULL,
	dec_cargImporte      DECIMAL(12,2) NOT NULL,
	CONSTRAINT PK_cargomantenimiento
		PRIMARY KEY (chr_monecodigo),
	KEY idx_cargomantenimiento01 (chr_monecodigo),
	CONSTRAINT fk_cargomantenimiento_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE RESTRICT
		ON UPDATE RESTRICT
) ENGINE = INNODB ;

CREATE TABLE contador (
	vch_conttabla        VARCHAR(30) NOT NULL,
	int_contitem         INTEGER NOT NULL,
	int_contlongitud     INTEGER NOT NULL,
	CONSTRAINT PK_contador
		PRIMARY KEY (vch_conttabla)
) ENGINE = INNODB ;


-- =============================================
-- Tablas del MASHUP (prefijo mash_)
-- Independientes de las tablas del SOA: ninguna FK cruza entre ambos grupos.
-- Los nombres de restricciones e indices tambien llevan el prefijo, porque en
-- MySQL deben ser unicos dentro de la base (p. ej. fk_cuenta_cliente ya existe en el SOA).
-- =============================================

-- ---------------------------------------------------------------------
-- Banca base
-- ---------------------------------------------------------------------
CREATE TABLE mash_clientes (
    id_cliente      BIGINT AUTO_INCREMENT PRIMARY KEY,
    identificacion  VARCHAR(20)  NOT NULL UNIQUE,
    nombre          VARCHAR(80)  NOT NULL,
    apellido        VARCHAR(80)  NOT NULL,
    correo          VARCHAR(120) NOT NULL UNIQUE,
    telefono        VARCHAR(20),
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE mash_usuarios (
    id_usuario     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente     BIGINT       NOT NULL UNIQUE,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    rol            VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT mash_fk_usuario_cliente
        FOREIGN KEY (id_cliente) REFERENCES mash_clientes (id_cliente),
    CONSTRAINT mash_chk_usuario_rol
        CHECK (rol IN ('CLIENTE', 'ADMIN'))
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE mash_cuentas (
    id_cuenta      BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente     BIGINT        NOT NULL,
    numero_cuenta  VARCHAR(30)   NOT NULL UNIQUE,
    tipo           VARCHAR(30)   NOT NULL,
    saldo          DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    moneda         CHAR(3)       NOT NULL DEFAULT 'USD',
    estado         VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA',
    CONSTRAINT mash_fk_cuenta_cliente
        FOREIGN KEY (id_cliente) REFERENCES mash_clientes (id_cliente),
    CONSTRAINT mash_chk_cuenta_saldo
        CHECK (saldo >= 0)
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE mash_movimientos (
    id_movimiento     BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cuenta         BIGINT        NOT NULL,
    tipo              VARCHAR(20)   NOT NULL,
    valor             DECIMAL(15,2) NOT NULL,
    fecha             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    descripcion       VARCHAR(255),
    saldo_resultante  DECIMAL(15,2) NOT NULL,
    CONSTRAINT mash_fk_movimiento_cuenta
        FOREIGN KEY (id_cuenta) REFERENCES mash_cuentas (id_cuenta),
    CONSTRAINT mash_chk_movimiento_valor
        CHECK (valor > 0),
    INDEX mash_idx_movimiento_cuenta_fecha (id_cuenta, fecha)
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Pagos QR
-- ---------------------------------------------------------------------
CREATE TABLE mash_establecimientos (
    id_establecimiento   BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre               VARCHAR(120) NOT NULL,
    ruc                  VARCHAR(20)  NOT NULL UNIQUE,
    direccion            VARCHAR(200),
    telefono             VARCHAR(20),
    correo               VARCHAR(120),
    id_cuenta_receptora  BIGINT       NOT NULL,
    estado               VARCHAR(20)  NOT NULL DEFAULT 'ACTIVO',
    fecha_registro       TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT mash_fk_establecimiento_cuenta
        FOREIGN KEY (id_cuenta_receptora) REFERENCES mash_cuentas (id_cuenta),
    CONSTRAINT mash_uq_cuenta_comercio
        UNIQUE (id_cuenta_receptora)
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE mash_codigos_qr (
    id_qr               BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_establecimiento  BIGINT      NOT NULL,
    token               CHAR(36)    NOT NULL UNIQUE,
    estado              VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion    DATETIME NULL,
    CONSTRAINT mash_fk_qr_establecimiento
        FOREIGN KEY (id_establecimiento) REFERENCES mash_establecimientos (id_establecimiento)
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE mash_pagos (
    id_pago             BIGINT AUTO_INCREMENT PRIMARY KEY,
    referencia          VARCHAR(50)   NOT NULL UNIQUE,
    id_cliente          BIGINT        NOT NULL,
    id_cuenta_origen    BIGINT        NOT NULL,
    id_establecimiento  BIGINT        NOT NULL,
    id_qr               BIGINT        NOT NULL,
    importe             DECIMAL(15,2) NOT NULL,
    moneda              CHAR(3)       NOT NULL DEFAULT 'USD',
    estado              VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    clave_idempotencia  VARCHAR(64)   NOT NULL UNIQUE,
    fecha_pago          TIMESTAMP NULL,
    fecha_creacion      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT mash_fk_pago_cliente
        FOREIGN KEY (id_cliente) REFERENCES mash_clientes (id_cliente),
    CONSTRAINT mash_fk_pago_cuenta
        FOREIGN KEY (id_cuenta_origen) REFERENCES mash_cuentas (id_cuenta),
    CONSTRAINT mash_fk_pago_establecimiento
        FOREIGN KEY (id_establecimiento) REFERENCES mash_establecimientos (id_establecimiento),
    CONSTRAINT mash_fk_pago_qr
        FOREIGN KEY (id_qr) REFERENCES mash_codigos_qr (id_qr),
    CONSTRAINT mash_chk_pago_importe
        CHECK (importe > 0)
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Agencias y rutas
-- Las coordenadas no tienen CHECK de rango a proposito: la prueba MAP12
-- exige que la aplicacion excluya una agencia mal registrada.
-- ---------------------------------------------------------------------
CREATE TABLE mash_agencias (
    id_agencia      BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo          VARCHAR(15)   NOT NULL UNIQUE,
    nombre          VARCHAR(100)  NOT NULL,
    direccion       VARCHAR(200)  NOT NULL,
    ciudad          VARCHAR(80)   NOT NULL,
    provincia       VARCHAR(80)   NOT NULL,
    telefono        VARCHAR(20),
    correo          VARCHAR(120),
    latitud         DECIMAL(10,7) NOT NULL,
    longitud        DECIMAL(10,7) NOT NULL,
    horario         VARCHAR(150),
    servicios       VARCHAR(500),
    estado          VARCHAR(20)   NOT NULL DEFAULT 'ACTIVA',
    fecha_registro  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT mash_chk_agencia_estado
        CHECK (estado IN ('ACTIVA', 'INACTIVA')),
    INDEX mash_idx_agencia_estado (estado)
) ENGINE = INNODB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;


-- Crear el usuario para acceso desde cualquier host ('%')
CREATE USER IF NOT EXISTS 'eureka_tg23'@'%' IDENTIFIED BY '<CLAVE_APP>';
GRANT ALL PRIVILEGES ON eurekabank_tg23.* TO 'eureka_tg23'@'%';

-- Crear el usuario para acceso desde localhost
CREATE USER IF NOT EXISTS 'eureka_tg23'@'localhost' IDENTIFIED BY '<CLAVE_APP>';
GRANT ALL PRIVILEGES ON eurekabank_tg23.* TO 'eureka_tg23'@'localhost';

-- Aplicar los cambios de privilegios
FLUSH PRIVILEGES;

-- Volver a la base de datos eurekabank_tg23 para terminar
USE eurekabank_tg23;
