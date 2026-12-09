/*
Empresa        :  EurekaBank
Software       :  Sistema de Cuentas de Ahorro
DBMS           :  SQL Server 2025
Base de Datos  :  eurekabank_tg22
Script         :  Crea la Base de Datos
Responsable    :  Ing. Eric Gustavo Coronel Castillo
Email          :  gcoronelc@gmail.com
Sitio Web      :  http://www.desarrollasoftware.com
Blog           :  http://gcoronelc.blogspot.com
Nota           :  Port a T-SQL del script MySQL de la raíz de 03. BDD (Crea_BD.sql).
                  Mismas tablas, columnas y restricciones.
*/

/*
Diferencias respecto a la versión MySQL:
1. Importes y saldos: DECIMAL(12,2) (igual que en MySQL; no se usa MONEY).
2. Fechas: DATE (igual que en MySQL; no se usa DATETIME en las tablas de negocio).
3. Las credenciales NO están en EMPLEADO sino en la tabla USUARIO (usuario,
   clave con su hash SHA-1 y estado), como en el esquema original de MySQL.
   Los empleados sin cuenta simplemente no tienen fila en USUARIO. PERMISO
   referencia a USUARIO. El servidor no consulta el estado del usuario.
4. logsession.ID usa IDENTITY(1,1) en lugar de AUTO_INCREMENT.
5. El usuario 'eureka_tg22' se crea como LOGIN de SQL Server (requiere autenticación
   mixta) con permisos de db_owner solo sobre la base eurekabank_tg22.
6. Los índices adicionales (KEY ...) del script MySQL no se crean; SQL Server
   no los genera por defecto para las claves foráneas.
7. Tablas del Mashup (mash_*): mismas columnas y restricciones que en MySQL,
   con IDENTITY(1,1), DATETIME2, BIT y NVARCHAR en los textos con tildes.
   Las restricciones llevan nombre (mash_pk_, mash_uq_, mash_chk_, mash_fk_, mash_df_).
*/

-- =============================================
-- Creación de la Base de Datos
-- =============================================

USE master;
GO

IF DB_ID(N'eurekabank_tg22') IS NOT NULL
BEGIN
	ALTER DATABASE eurekabank_tg22 SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
	DROP DATABASE eurekabank_tg22;
END;
GO

CREATE DATABASE eurekabank_tg22;
GO

-- La base debe quedar en MULTI_USER (necesario en AWS RDS): en SINGLE_USER solo
-- admite una conexión y el servidor falla con "Cannot open database".
ALTER DATABASE eurekabank_tg22 SET MULTI_USER WITH ROLLBACK IMMEDIATE;
GO


-- =============================================
-- Seleccionar la Base de Datos
-- =============================================

USE eurekabank_tg22;
GO


-- =============================================
-- Creación de los Objetos de la Base de Datos
-- =============================================

CREATE TABLE tipomovimiento (
	chr_tipocodigo       CHAR(3) NOT NULL,
	vch_tipodescripcion  VARCHAR(40) NOT NULL,
	vch_tipoaccion       VARCHAR(10) NOT NULL,
	vch_tipoestado       VARCHAR(15) NOT NULL
		CONSTRAINT df_tipomovimiento_vch_tipoestado DEFAULT 'ACTIVO',
	CONSTRAINT PK_tipomovimiento
		PRIMARY KEY (chr_tipocodigo),
	CONSTRAINT chk_tipomovimiento_vch_tipoaccion
		CHECK (vch_tipoaccion IN ('INGRESO', 'SALIDA')),
	CONSTRAINT chk_tipomovimiento_vch_tipoestado
		CHECK (vch_tipoestado IN ('ACTIVO', 'ANULADO', 'CANCELADO'))
);
GO


CREATE TABLE sucursal (
	chr_sucucodigo       CHAR(3) NOT NULL,
	vch_sucunombre       VARCHAR(50) NOT NULL,
	vch_sucuciudad       VARCHAR(30) NOT NULL,
	vch_sucudireccion    VARCHAR(50) NULL,
	int_sucucontcuenta   INTEGER NOT NULL,
	CONSTRAINT PK_sucursal
		PRIMARY KEY (chr_sucucodigo)
);
GO


CREATE TABLE empleado (
	chr_emplcodigo       CHAR(4) NOT NULL,
	vch_emplpaterno      VARCHAR(25) NOT NULL,
	vch_emplmaterno      VARCHAR(25) NOT NULL,
	vch_emplnombre       VARCHAR(30) NOT NULL,
	vch_emplciudad       VARCHAR(30) NOT NULL,
	vch_empldireccion    VARCHAR(50) NULL,
	CONSTRAINT PK_empleado PRIMARY KEY (chr_emplcodigo)
);
GO


CREATE TABLE usuario (
	chr_emplcodigo       CHAR(4) NOT NULL,
	vch_emplusuario      VARCHAR(20) NOT NULL,
	vch_emplclave        VARCHAR(50) NOT NULL,
	vch_emplestado       VARCHAR(15) NULL
		CONSTRAINT df_usuario_vch_emplestado DEFAULT 'ACTIVO',
	CONSTRAINT PK_Usuario PRIMARY KEY (chr_emplcodigo),
	CONSTRAINT U_Usuario_vch_emplusuario UNIQUE (vch_emplusuario),
	CONSTRAINT chk_usuario_vch_emplestado
		CHECK ( vch_emplestado IN ('ACTIVO', 'ANULADO', 'CANCELADO') ),
	CONSTRAINT FK_Usuario_Empleado
		FOREIGN KEY (chr_emplcodigo) REFERENCES empleado (chr_emplcodigo)
);
GO


CREATE TABLE modulo (
	int_moducodigo       INTEGER NOT NULL,
	vch_modunombre       VARCHAR(50) NULL,
	vch_moduestado       VARCHAR(15) NOT NULL
		CONSTRAINT df_modulo_vch_moduestado DEFAULT 'ACTIVO',
	CONSTRAINT PK_Modulo PRIMARY KEY (int_moducodigo),
	CONSTRAINT chk_modulo_vch_moduestado
		CHECK (vch_moduestado IN ('ACTIVO', 'ANULADO', 'CANCELADO'))
);
GO


CREATE TABLE permiso (
	chr_emplcodigo       CHAR(4) NOT NULL,
	int_moducodigo       INTEGER NOT NULL,
	vch_permestado       VARCHAR(15) NOT NULL
		CONSTRAINT df_permiso_vch_permestado DEFAULT 'ACTIVO',
	CONSTRAINT PK_Permiso PRIMARY KEY (chr_emplcodigo, int_moducodigo),
	CONSTRAINT chk_permiso_vch_permestado
		CHECK (vch_permestado IN ('ACTIVO', 'ANULADO', 'CANCELADO')),
	CONSTRAINT FK_Permiso_Modulo
		FOREIGN KEY (int_moducodigo) REFERENCES modulo (int_moducodigo),
	CONSTRAINT FK_Permiso_Usuario
		FOREIGN KEY (chr_emplcodigo) REFERENCES usuario (chr_emplcodigo)
);
GO


CREATE TABLE logsession (
	ID                   INT IDENTITY(1,1) NOT NULL,
	chr_emplcodigo       CHAR(4) NOT NULL,
	fec_ingreso          DATETIME NOT NULL,
	fec_salida           DATETIME NULL,
	ip                   VARCHAR(20) NOT NULL
		CONSTRAINT df_logsession_ip DEFAULT 'NONE',
	hostname             VARCHAR(100) NOT NULL
		CONSTRAINT df_logsession_hostname DEFAULT 'NONE',
	CONSTRAINT PK_LOG_SESSION PRIMARY KEY (ID),
	CONSTRAINT fk_log_session_empleado
		FOREIGN KEY (chr_emplcodigo)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE asignado (
	chr_asigcodigo       CHAR(6) NOT NULL,
	chr_sucucodigo       CHAR(3) NOT NULL,
	chr_emplcodigo       CHAR(4) NOT NULL,
	dtt_asigfechaalta    DATE NOT NULL,
	dtt_asigfechabaja    DATE NULL,
	CONSTRAINT PK_asignado
		PRIMARY KEY (chr_asigcodigo),
	CONSTRAINT fk_asignado_empleado
		FOREIGN KEY (chr_emplcodigo)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT fk_asignado_sucursal
		FOREIGN KEY (chr_sucucodigo)
		REFERENCES sucursal (chr_sucucodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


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
);
GO


CREATE TABLE moneda (
	chr_monecodigo       CHAR(2) NOT NULL,
	vch_monedescripcion  VARCHAR(20) NOT NULL,
	CONSTRAINT PK_moneda
		PRIMARY KEY (chr_monecodigo)
);
GO


CREATE TABLE cuenta (
	chr_cuencodigo       CHAR(8) NOT NULL,
	chr_monecodigo       CHAR(2) NOT NULL,
	chr_sucucodigo       CHAR(3) NOT NULL,
	chr_emplcreacuenta   CHAR(4) NOT NULL,
	chr_cliecodigo       CHAR(5) NOT NULL,
	dec_cuensaldo        DECIMAL(12,2) NOT NULL,
	dtt_cuenfechacreacion DATE NOT NULL,
	vch_cuenestado       VARCHAR(15) NOT NULL
		CONSTRAINT df_cuenta_vch_cuenestado DEFAULT 'ACTIVO',
	int_cuencontmov      INTEGER NOT NULL,
	chr_cuenclave        CHAR(6) NOT NULL,
	CONSTRAINT chk_cuenta_chr_cuenestado
		CHECK (vch_cuenestado IN ('ACTIVO', 'ANULADO', 'CANCELADO')),
	CONSTRAINT PK_cuenta
		PRIMARY KEY (chr_cuencodigo),
	CONSTRAINT fk_cuenta_cliente
		FOREIGN KEY (chr_cliecodigo)
		REFERENCES cliente (chr_cliecodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT fk_cuente_empleado
		FOREIGN KEY (chr_emplcreacuenta)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT fk_cuenta_sucursal
		FOREIGN KEY (chr_sucucodigo)
		REFERENCES sucursal (chr_sucucodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT fk_cuenta_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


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
	CONSTRAINT fk_movimiento_tipomovimiento
		FOREIGN KEY (chr_tipocodigo)
		REFERENCES tipomovimiento (chr_tipocodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT fk_movimiento_empleado
		FOREIGN KEY (chr_emplcodigo)
		REFERENCES empleado (chr_emplcodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT fk_movimiento_cuenta
		FOREIGN KEY (chr_cuencodigo)
		REFERENCES cuenta (chr_cuencodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE parametro (
	chr_paracodigo       CHAR(3) NOT NULL,
	vch_paradescripcion  VARCHAR(50) NOT NULL,
	vch_paravalor        VARCHAR(70) NOT NULL,
	vch_paraestado       VARCHAR(15) NOT NULL
		CONSTRAINT df_parametro_vch_paraestado DEFAULT 'ACTIVO',
	CONSTRAINT chk_parametro_vch_paraestado
		CHECK (vch_paraestado IN ('ACTIVO', 'ANULADO', 'CANCELADO')),
	CONSTRAINT PK_parametro
		PRIMARY KEY (chr_paracodigo)
);
GO


CREATE TABLE interesmensual (
	chr_monecodigo       CHAR(2) NOT NULL,
	dec_inteimporte      DECIMAL(12,2) NOT NULL,
	CONSTRAINT PK_interesmensual
		PRIMARY KEY (chr_monecodigo),
	CONSTRAINT fk_interesmensual_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE costomovimiento (
	chr_monecodigo       CHAR(2) NOT NULL,
	dec_costimporte      DECIMAL(12,2) NOT NULL,
	CONSTRAINT PK_costomovimiento
		PRIMARY KEY (chr_monecodigo),
	CONSTRAINT fk_costomovimiento_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE cargomantenimiento (
	chr_monecodigo       CHAR(2) NOT NULL,
	dec_cargMontoMaximo  DECIMAL(12,2) NOT NULL,
	dec_cargImporte      DECIMAL(12,2) NOT NULL,
	CONSTRAINT PK_cargomantenimiento
		PRIMARY KEY (chr_monecodigo),
	CONSTRAINT fk_cargomantenimiento_moneda
		FOREIGN KEY (chr_monecodigo)
		REFERENCES moneda (chr_monecodigo)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE contador (
	vch_conttabla        VARCHAR(30) NOT NULL,
	int_contitem         INTEGER NOT NULL,
	int_contlongitud     INTEGER NOT NULL,
	CONSTRAINT PK_contador
		PRIMARY KEY (vch_conttabla)
);
GO


-- =============================================
-- Tablas del MASHUP (prefijo mash_)
-- Independientes de las tablas del SOA: ninguna FK cruza entre ambos grupos.
-- Los nombres de las restricciones e índices también llevan el prefijo mash_,
-- porque deben ser únicos dentro de la base (fk_cuenta_cliente ya existe en el SOA).
-- Equivalencias con la versión MySQL: AUTO_INCREMENT -> IDENTITY(1,1);
-- TIMESTAMP -> DATETIME2 con SYSDATETIME(); BOOLEAN -> BIT; textos con tildes -> NVARCHAR.
-- =============================================

-- ---------------------------------------------------------------------
-- Banca base
-- ---------------------------------------------------------------------
CREATE TABLE mash_clientes (
	id_cliente      BIGINT IDENTITY(1,1) NOT NULL,
	identificacion  VARCHAR(20)   NOT NULL,
	nombre          NVARCHAR(80)  NOT NULL,
	apellido        NVARCHAR(80)  NOT NULL,
	correo          VARCHAR(120)  NOT NULL,
	telefono        VARCHAR(20)   NULL,
	fecha_registro  DATETIME2     NULL
		CONSTRAINT mash_df_cliente_fecha_registro DEFAULT SYSDATETIME(),
	CONSTRAINT mash_pk_clientes
		PRIMARY KEY (id_cliente),
	CONSTRAINT mash_uq_cliente_identificacion
		UNIQUE (identificacion),
	CONSTRAINT mash_uq_cliente_correo
		UNIQUE (correo)
);
GO


CREATE TABLE mash_usuarios (
	id_usuario     BIGINT IDENTITY(1,1) NOT NULL,
	id_cliente     BIGINT        NOT NULL,
	username       VARCHAR(50)   NOT NULL,
	password_hash  VARCHAR(255)  NOT NULL,
	rol            VARCHAR(20)   NOT NULL
		CONSTRAINT mash_df_usuario_rol DEFAULT 'CLIENTE',
	activo         BIT           NOT NULL
		CONSTRAINT mash_df_usuario_activo DEFAULT 1,
	CONSTRAINT mash_pk_usuarios
		PRIMARY KEY (id_usuario),
	CONSTRAINT mash_uq_usuario_cliente
		UNIQUE (id_cliente),
	CONSTRAINT mash_uq_usuario_username
		UNIQUE (username),
	CONSTRAINT mash_chk_usuario_rol
		CHECK (rol IN ('CLIENTE', 'ADMIN')),
	CONSTRAINT mash_fk_usuario_cliente
		FOREIGN KEY (id_cliente)
		REFERENCES mash_clientes (id_cliente)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE mash_cuentas (
	id_cuenta      BIGINT IDENTITY(1,1) NOT NULL,
	id_cliente     BIGINT         NOT NULL,
	numero_cuenta  VARCHAR(30)    NOT NULL,
	tipo           VARCHAR(30)    NOT NULL,
	saldo          DECIMAL(15,2)  NOT NULL
		CONSTRAINT mash_df_cuenta_saldo DEFAULT 0.00,
	moneda         CHAR(3)        NOT NULL
		CONSTRAINT mash_df_cuenta_moneda DEFAULT 'USD',
	estado         VARCHAR(20)    NOT NULL
		CONSTRAINT mash_df_cuenta_estado DEFAULT 'ACTIVA',
	CONSTRAINT mash_pk_cuentas
		PRIMARY KEY (id_cuenta),
	CONSTRAINT mash_uq_cuenta_numero
		UNIQUE (numero_cuenta),
	CONSTRAINT mash_chk_cuenta_saldo
		CHECK (saldo >= 0),
	CONSTRAINT mash_fk_cuenta_cliente
		FOREIGN KEY (id_cliente)
		REFERENCES mash_clientes (id_cliente)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE mash_movimientos (
	id_movimiento     BIGINT IDENTITY(1,1) NOT NULL,
	id_cuenta         BIGINT         NOT NULL,
	tipo              VARCHAR(20)    NOT NULL,
	valor             DECIMAL(15,2)  NOT NULL,
	fecha             DATETIME2      NOT NULL
		CONSTRAINT mash_df_movimiento_fecha DEFAULT SYSDATETIME(),
	descripcion       NVARCHAR(255)  NULL,
	saldo_resultante  DECIMAL(15,2)  NOT NULL,
	CONSTRAINT mash_pk_movimientos
		PRIMARY KEY (id_movimiento),
	CONSTRAINT mash_chk_movimiento_valor
		CHECK (valor > 0),
	CONSTRAINT mash_fk_movimiento_cuenta
		FOREIGN KEY (id_cuenta)
		REFERENCES mash_cuentas (id_cuenta)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO

CREATE INDEX mash_idx_movimiento_cuenta_fecha
	ON mash_movimientos (id_cuenta, fecha);
GO


-- ---------------------------------------------------------------------
-- Pagos QR
-- ---------------------------------------------------------------------
CREATE TABLE mash_establecimientos (
	id_establecimiento   BIGINT IDENTITY(1,1) NOT NULL,
	nombre               NVARCHAR(120) NOT NULL,
	ruc                  VARCHAR(20)   NOT NULL,
	direccion            NVARCHAR(200) NULL,
	telefono             VARCHAR(20)   NULL,
	correo               VARCHAR(120)  NULL,
	id_cuenta_receptora  BIGINT        NOT NULL,
	estado               VARCHAR(20)   NOT NULL
		CONSTRAINT mash_df_establecimiento_estado DEFAULT 'ACTIVO',
	fecha_registro       DATETIME2     NULL
		CONSTRAINT mash_df_establecimiento_fecha_registro DEFAULT SYSDATETIME(),
	CONSTRAINT mash_pk_establecimientos
		PRIMARY KEY (id_establecimiento),
	CONSTRAINT mash_uq_establecimiento_ruc
		UNIQUE (ruc),
	CONSTRAINT mash_uq_cuenta_comercio
		UNIQUE (id_cuenta_receptora),
	CONSTRAINT mash_fk_establecimiento_cuenta
		FOREIGN KEY (id_cuenta_receptora)
		REFERENCES mash_cuentas (id_cuenta)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE mash_codigos_qr (
	id_qr               BIGINT IDENTITY(1,1) NOT NULL,
	id_establecimiento  BIGINT       NOT NULL,
	token               CHAR(36)     NOT NULL,
	estado              VARCHAR(20)  NOT NULL
		CONSTRAINT mash_df_qr_estado DEFAULT 'ACTIVO',
	fecha_creacion      DATETIME2    NULL
		CONSTRAINT mash_df_qr_fecha_creacion DEFAULT SYSDATETIME(),
	fecha_expiracion    DATETIME2    NULL,
	CONSTRAINT mash_pk_codigos_qr
		PRIMARY KEY (id_qr),
	CONSTRAINT mash_uq_qr_token
		UNIQUE (token),
	CONSTRAINT mash_fk_qr_establecimiento
		FOREIGN KEY (id_establecimiento)
		REFERENCES mash_establecimientos (id_establecimiento)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


CREATE TABLE mash_pagos (
	id_pago             BIGINT IDENTITY(1,1) NOT NULL,
	referencia          VARCHAR(50)    NOT NULL,
	id_cliente          BIGINT         NOT NULL,
	id_cuenta_origen    BIGINT         NOT NULL,
	id_establecimiento  BIGINT         NOT NULL,
	id_qr               BIGINT         NOT NULL,
	importe             DECIMAL(15,2)  NOT NULL,
	moneda              CHAR(3)        NOT NULL
		CONSTRAINT mash_df_pago_moneda DEFAULT 'USD',
	estado              VARCHAR(20)    NOT NULL
		CONSTRAINT mash_df_pago_estado DEFAULT 'PENDIENTE',
	clave_idempotencia  VARCHAR(64)    NOT NULL,
	fecha_pago          DATETIME2      NULL,
	fecha_creacion      DATETIME2      NULL
		CONSTRAINT mash_df_pago_fecha_creacion DEFAULT SYSDATETIME(),
	CONSTRAINT mash_pk_pagos
		PRIMARY KEY (id_pago),
	CONSTRAINT mash_uq_pago_referencia
		UNIQUE (referencia),
	CONSTRAINT mash_uq_pago_clave
		UNIQUE (clave_idempotencia),
	CONSTRAINT mash_chk_pago_importe
		CHECK (importe > 0),
	CONSTRAINT mash_fk_pago_cliente
		FOREIGN KEY (id_cliente)
		REFERENCES mash_clientes (id_cliente)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT mash_fk_pago_cuenta
		FOREIGN KEY (id_cuenta_origen)
		REFERENCES mash_cuentas (id_cuenta)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT mash_fk_pago_establecimiento
		FOREIGN KEY (id_establecimiento)
		REFERENCES mash_establecimientos (id_establecimiento)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION,
	CONSTRAINT mash_fk_pago_qr
		FOREIGN KEY (id_qr)
		REFERENCES mash_codigos_qr (id_qr)
		ON DELETE NO ACTION
		ON UPDATE NO ACTION
);
GO


-- ---------------------------------------------------------------------
-- Agencias y rutas
-- Las coordenadas no tienen CHECK de rango a propósito: la prueba MAP12
-- exige que la aplicación excluya una agencia mal registrada.
-- ---------------------------------------------------------------------
CREATE TABLE mash_agencias (
	id_agencia      BIGINT IDENTITY(1,1) NOT NULL,
	codigo          VARCHAR(15)    NOT NULL,
	nombre          NVARCHAR(100)  NOT NULL,
	direccion       NVARCHAR(200)  NOT NULL,
	ciudad          NVARCHAR(80)   NOT NULL,
	provincia       NVARCHAR(80)   NOT NULL,
	telefono        VARCHAR(20)    NULL,
	correo          VARCHAR(120)   NULL,
	latitud         DECIMAL(10,7)  NOT NULL,
	longitud        DECIMAL(10,7)  NOT NULL,
	horario         NVARCHAR(150)  NULL,
	servicios       NVARCHAR(500)  NULL,
	estado          VARCHAR(20)    NOT NULL
		CONSTRAINT mash_df_agencia_estado DEFAULT 'ACTIVA',
	fecha_registro  DATETIME2      NULL
		CONSTRAINT mash_df_agencia_fecha_registro DEFAULT SYSDATETIME(),
	CONSTRAINT mash_pk_agencias
		PRIMARY KEY (id_agencia),
	CONSTRAINT mash_uq_agencia_codigo
		UNIQUE (codigo),
	CONSTRAINT mash_chk_agencia_estado
		CHECK (estado IN ('ACTIVA', 'INACTIVA'))
);
GO

CREATE INDEX mash_idx_agencia_estado
	ON mash_agencias (estado);
GO


-- =============================================
-- Usuario de la aplicación: solo sobre la base eurekabank_tg22
-- (requiere autenticación mixta: SQL Server y Windows)
-- =============================================

USE master;
GO

IF NOT EXISTS ( SELECT 1 FROM sys.server_principals WHERE name = N'eureka_tg22' )
BEGIN
	CREATE LOGIN eureka_tg22 WITH PASSWORD = N'<CLAVE_APP>', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF;
END;
GO

USE eurekabank_tg22;
GO

CREATE USER eureka_tg22 FOR LOGIN eureka_tg22;
GO

ALTER ROLE db_owner ADD MEMBER eureka_tg22;
GO
