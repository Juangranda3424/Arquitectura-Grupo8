/*
Empresa        :  EurekaBank
Software       :  Sistema de Cuentas de Ahorro
DBMS           :  SQL Server 2025
Base de Datos  :  eurekabank_tg24
Script         :  Carga Datos
Responsable    :  Ing. Eric Gustavo Coronel Castillo
Email          :  gcoronelc@gmail.com
Sitio Web      :  www.desarrollasoftware.com
Blog           :  http://gcoronelc.blogspot.com
Nota           :  Port a T-SQL del script MySQL de la raíz de 03. BDD (Carga_Datos.sql).
                  Mismos datos; se ejecuta en una sola transacción.
                  Las claves de usuario se cargan con HASHBYTES('SHA1', ...) en
                  hexadecimal (mayúscula), el equivalente de SHA() de MySQL.
*/

USE eurekabank_tg24;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRANSACTION;

-- ============================
-- Tabla: moneda
-- ============================
insert into moneda values ( '01', 'Soles' );
insert into moneda values ( '02', 'Dolares' );

-- ============================
-- Tabla: cargomantenimiento
-- ============================
insert into cargomantenimiento values ( '01', 3500.00, 7.00 );
insert into cargomantenimiento values ( '02', 1200.00, 2.50 );

-- ============================
-- Tabla: costomovimiento
-- ============================
insert into costomovimiento values ( '01', 2.00 );
insert into costomovimiento values ( '02', 0.60 );

-- ============================
-- Tabla: interesmensual
-- ============================
insert into interesmensual values ( '01', 0.70 );
insert into interesmensual values ( '02', 0.60 );

-- ============================
-- Tabla: tipomovimiento
-- ============================
insert into tipomovimiento values( '001', 'Apertura de Cuenta', 'INGRESO', 'ACTIVO' );
insert into tipomovimiento values( '002', 'Cancelar Cuenta', 'SALIDA', 'ACTIVO' );
insert into tipomovimiento values( '003', 'Deposito', 'INGRESO', 'ACTIVO' );
insert into tipomovimiento values( '004', 'Retiro', 'SALIDA', 'ACTIVO' );
insert into tipomovimiento values( '005', 'Interes', 'INGRESO', 'ACTIVO' );
insert into tipomovimiento values( '006', 'Mantenimiento', 'SALIDA', 'ACTIVO' );
insert into tipomovimiento values( '007', 'ITF', 'SALIDA', 'ACTIVO' );
insert into tipomovimiento values( '008', 'Transferencia', 'INGRESO', 'ACTIVO' );
insert into tipomovimiento values( '009', 'Transferencia', 'SALIDA', 'ACTIVO' );
insert into tipomovimiento values( '010', 'Cargo por Movimiento', 'SALIDA', 'ACTIVO' );

-- ============================
-- Tabla: sucursal
-- ============================
insert into sucursal values( '001', 'Sipan', 'Chiclayo', 'Av. Balta 1456', 2 );
insert into sucursal values( '002', 'Chan Chan', 'Trujillo', 'Jr. Independencia 456', 3 );
insert into sucursal values( '003', 'Los Olivos', 'Lima', 'Av. Central 1234', 1 );
insert into sucursal values( '004', 'Pardo', 'Lima', 'Av. Pardo 345 - Miraflores', 0 );
insert into sucursal values( '005', 'Misti', 'Arequipa', 'Bolivar 546', 0 );
insert into sucursal values( '006', 'Machupicchu', 'Cusco', 'Calle El Sol 534', 0 );
insert into sucursal values( '007', 'Grau', 'Piura', 'Av. Grau 1528', 0 );

-- ============================
-- Tabla: empleado
-- ============================
INSERT INTO empleado VALUES( '9999', 'Internet', 'Internet', 'internet', 'Internet', 'internet' );
INSERT INTO empleado VALUES( '0001', 'Romero', 'Castillo', 'Carlos Alberto', 'Trujillo', 'Call1 1 Nro. 456' );
INSERT INTO empleado VALUES( '0002', 'Castro', 'Vargas', 'Lidia', 'Lima', 'Federico Villarreal 456 - SMP' );
INSERT INTO empleado VALUES( '0003', 'Reyes', 'Ortiz', 'Claudia', 'Lima', N'Av. Aviación 3456 - San Borja' );
INSERT INTO empleado VALUES( '0004', 'Ramos', 'Garibay', 'Angelica', 'Chiclayo', 'Calle Barcelona 345' );
INSERT INTO empleado VALUES( '0005', 'Ruiz', 'Zabaleta', 'Claudia', 'Cusco', 'Calle Cruz Verde 364' );
INSERT INTO empleado VALUES( '0006', 'Cruz', 'Tarazona', 'Ricardo', 'Areguipa', 'Calle La Gruta 304' );
INSERT INTO empleado VALUES( '0007', 'Diaz', 'Flores', 'Edith', 'Lima', 'Av. Pardo 546' );
INSERT INTO empleado VALUES( '0008', 'Sarmiento', 'Bellido', 'Claudia Rocio', 'Areguipa', 'Calle Alfonso Ugarte 1567' );
INSERT INTO empleado VALUES( '0009', 'Pachas', 'Sifuentes', 'Luis Alberto', 'Trujillo', 'Francisco Pizarro 1263' );
INSERT INTO empleado VALUES( '0010', 'Tello', 'Alarcon', 'Hugo Valentin', 'Cusco', 'Los Angeles 865' );
INSERT INTO empleado VALUES( '0011', 'Carrasco', 'Vargas', 'Pedro Hugo', 'Chiclayo', 'Av. Balta 1265' );
INSERT INTO empleado VALUES( '0012', 'Mendoza', 'Jara', 'Monica Valeria', 'Lima', 'Calle Las Toronjas 450' );
INSERT INTO empleado VALUES( '0013', 'Espinoza', 'Melgar', 'Victor Eduardo', 'Huancayo', 'Av. San Martin 6734 Dpto. 508 ' );
INSERT INTO empleado VALUES( '0014', 'Hidalgo', 'Sandoval', 'Milagros Leonor', 'Chiclayo', 'Av. Luis Gonzales 1230' );
INSERT INTO empleado VALUES( '0015', 'LDU', 'ESPE', 'Monster', 'Quito', 'Av. Gonzalez Suarez 593' );

-- ============================
-- Tabla: usuario
-- (la clave se guarda con su hash SHA-1, como en el original)
-- ============================
INSERT INTO usuario VALUES( '9999', 'internet',      CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'internet'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0001', 'cromero',       CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'chicho'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0002', 'lcastro',       CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'flaca'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0003', 'creyes',        CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'linda'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0004', 'aramos',        CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'china'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0005', 'cvalencia',     CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'angel'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0006', 'rcruz',         CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'cerebro'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0007', 'ediaz',         CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'princesa'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0008', 'csarmiento',    CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'chinita'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0009', 'lpachas',       CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'gato'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0010', 'htello',        CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'machupichu'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0011', 'pcarrasco',     CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'tinajones'), 2), 'ACTIVO' );
INSERT INTO usuario VALUES( '0015', 'monster',       CONVERT(VARCHAR(40), HASHBYTES('SHA1', 'monster9'), 2), 'ACTIVO' );

-- Tabla: modulo

INSERT INTO modulo VALUES( 1, 'Procesos', 'ACTIVO');
INSERT INTO modulo VALUES( 2, 'Tablas', 'ACTIVO');
INSERT INTO modulo VALUES( 3, 'Consultas', 'ACTIVO');
INSERT INTO modulo VALUES( 4, 'Reportes', 'ACTIVO');
INSERT INTO modulo VALUES( 5, 'Util', 'ACTIVO');
INSERT INTO modulo VALUES( 6, 'Seguridad', 'ACTIVO');

-- Tabla: permiso

-- Usuario: 0001
INSERT INTO permiso VALUES( '0001', 1, 'ACTIVO');
INSERT INTO permiso VALUES( '0001', 2, 'ACTIVO');
INSERT INTO permiso VALUES( '0001', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0001', 4, 'ACTIVO');
INSERT INTO permiso VALUES( '0001', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0001', 6, 'ACTIVO');

-- Usuario: 0002
INSERT INTO permiso VALUES( '0002', 1, 'ACTIVO');
INSERT INTO permiso VALUES( '0002', 2, 'ACTIVO');
INSERT INTO permiso VALUES( '0002', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0002', 4, 'ACTIVO');
INSERT INTO permiso VALUES( '0002', 5, 'CANCELADO');
INSERT INTO permiso VALUES( '0002', 6, 'CANCELADO');

-- Usuario: 0003
INSERT INTO permiso VALUES( '0003', 1, 'ACTIVO');
INSERT INTO permiso VALUES( '0003', 2, 'CANCELADO');
INSERT INTO permiso VALUES( '0003', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0003', 4, 'ACTIVO');
INSERT INTO permiso VALUES( '0003', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0003', 6, 'CANCELADO');

-- Usuario: 0004
INSERT INTO permiso VALUES( '0004', 1, 'CANCELADO');
INSERT INTO permiso VALUES( '0004', 2, 'ACTIVO');
INSERT INTO permiso VALUES( '0004', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0004', 4, 'CANCELADO');
INSERT INTO permiso VALUES( '0004', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0004', 6, 'CANCELADO');

-- Usuario: 0005
INSERT INTO permiso VALUES( '0005', 1, 'ACTIVO');
INSERT INTO permiso VALUES( '0005', 2, 'CANCELADO');
INSERT INTO permiso VALUES( '0005', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0005', 4, 'ACTIVO');
INSERT INTO permiso VALUES( '0005', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0005', 6, 'CANCELADO');

-- Usuario: 0006
INSERT INTO permiso VALUES( '0006', 1, 'ACTIVO');
INSERT INTO permiso VALUES( '0006', 2, 'ACTIVO');
INSERT INTO permiso VALUES( '0006', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0006', 4, 'ACTIVO');
INSERT INTO permiso VALUES( '0006', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0006', 6, 'ACTIVO');

-- Usuario: 0007
INSERT INTO permiso VALUES( '0007', 1, 'CANCELADO');
INSERT INTO permiso VALUES( '0007', 2, 'ACTIVO');
INSERT INTO permiso VALUES( '0007', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0007', 4, 'CANCELADO');
INSERT INTO permiso VALUES( '0007', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0007', 6, 'CANCELADO');

-- Usuario: 0015
INSERT INTO permiso VALUES( '0015', 1, 'ACTIVO');
INSERT INTO permiso VALUES( '0015', 2, 'ACTIVO');
INSERT INTO permiso VALUES( '0015', 3, 'ACTIVO');
INSERT INTO permiso VALUES( '0015', 4, 'ACTIVO');
INSERT INTO permiso VALUES( '0015', 5, 'ACTIVO');
INSERT INTO permiso VALUES( '0015', 6, 'ACTIVO');

-- ============================
-- Tabla: asignado
-- ============================
insert into asignado values( '000001', '001', '0004', '20071115', null );
insert into asignado values( '000002', '002', '0001', '20071120', null );
insert into asignado values( '000003', '003', '0002', '20071128', null );
insert into asignado values( '000004', '004', '0003', '20071212', '20080325' );
insert into asignado values( '000005', '005', '0006', '20071220', null );
insert into asignado values( '000006', '006', '0005', '20080105', '20090415' );
insert into asignado values( '000007', '004', '0007', '20080107', null );
insert into asignado values( '000008', '005', '0008', '20080107', null );
insert into asignado values( '000009', '001', '0011', '20080108', null );
insert into asignado values( '000010', '002', '0009', '20080108', null );
insert into asignado values( '000011', '006', '0010', '20080108', null );
insert into asignado values( '000012', '004', '0005', '20090416', null );
insert into asignado values( '000013', '002', '0015', '20220101', null );

-- ============================
-- Tabla: parametro
-- ============================
insert into parametro values( '001', 'ITF - Impuesto a la Transacciones Financieras', '0.08', 'ACTIVO' );
insert into parametro values( '002', N'Número de Operaciones Sin Costo', '15', 'ACTIVO' );

-- ============================
-- Tabla: cliente
-- ============================
insert into cliente values( '00001', 'CORONEL', 'CASTILLO', 'ERIC GUSTAVO', '06914897', 'LIMA', 'LOS OLIVOS', '9666-4457', 'gcoronel@viabcp.com' );
insert into cliente values( '00002', 'VALENCIA', 'MORALES', 'PEDRO HUGO', '01576173', 'LIMA', 'MAGDALENA', '924-7834', 'pvalencia@terra.com.pe' );
insert into cliente values( '00003', 'MARCELO', 'VILLALOBOS', 'RICARDO', '10762367', 'LIMA', 'LINCE', '993-62966', 'ricardomarcelo@hotmail.com' );
insert into cliente values( '00004', 'ROMERO', 'CASTILLO', 'CARLOS ALBERTO', '06531983', 'LIMA', 'LOS OLIVOS', '865-84762', 'c.romero@hotmail.com' );
insert into cliente values( '00005', 'ARANDA', 'LUNA', 'ALAN ALBERTO', '10875611', 'LIMA', 'SAN ISIDRO', '834-67125', 'a.aranda@hotmail.com' );
insert into cliente values( '00006', 'AYALA', 'PAZ', 'JORGE LUIS', '10679245', 'LIMA', 'SAN BORJA', '963-34769', 'j.ayala@yahoo.com' );
insert into cliente values( '00007', 'CHAVEZ', 'CANALES', 'EDGAR RAFAEL', '10145693', 'LIMA', 'MIRAFLORES', '999-96673', 'e.chavez@gmail.com' );
insert into cliente values( '00008', 'FLORES', 'CHAFLOQUE', 'ROSA LIZET', '10773456', 'LIMA', 'LA MOLINA', '966-87567', 'r.florez@hotmail.com' );
insert into cliente values( '00009', 'FLORES', 'CASTILLO', 'CRISTIAN RAFAEL', '10346723', 'LIMA', 'LOS OLIVOS', '978-43768', 'c.flores@hotmail.com' );
insert into cliente values( '00010', 'GONZALES', 'GARCIA', 'GABRIEL ALEJANDRO', '10192376', 'LIMA', 'SAN MIGUEL', '945-56782', 'g.gonzales@yahoo.es' );
insert into cliente values( '00011', 'LAY', 'VALLEJOS', 'JUAN CARLOS', '10942287', 'LIMA', 'LINCE', '956-12657', 'j.lay@peru.com' );
insert into cliente values( '00012', 'MONTALVO', 'SOTO', 'DEYSI LIDIA', '10612376', 'LIMA', 'SURCO', '965-67235', 'd.montalvo@hotmail.com' );
insert into cliente values( '00013', 'RICALDE', 'RAMIREZ', 'ROSARIO ESMERALDA', '10761324', 'LIMA', 'MIRAFLORES', '991-23546', 'r.ricalde@gmail.com' );
insert into cliente values( '00014', 'RODRIGUEZ', 'FLORES', 'ENRIQUE MANUEL', '10773345', 'LIMA', 'LINCE', '976-82838', 'e.rodriguez@gmail.com' );
insert into cliente values( '00015', 'ROJAS', 'OSCANOA', 'FELIX NINO', '10238943', 'LIMA', 'LIMA', '962-32158', 'f.rojas@yahoo.com' );
insert into cliente values( '00016', 'TEJADA', 'DEL AGUILA', 'TANIA LORENA', '10446791', 'LIMA', 'PUEBLO LIBRE', '966-23854', 't.tejada@hotmail.com' );
insert into cliente values( '00017', 'VALDEVIESO', 'LEYVA', 'LIDIA ROXANA', '10452682', 'LIMA', 'SURCO', '956-78951', 'r.valdivieso@terra.com.pe' );
insert into cliente values( '00018', 'VALENTIN', 'COTRINA', 'JUAN DIEGO', '10398247', 'LIMA', 'LA MOLINA', '921-12456', 'j.valentin@terra.com.pe' );
insert into cliente values( '00019', 'YAURICASA', 'BAUTISTA', 'YESABETH', '10934584', 'LIMA', 'MAGDALENA', '977-75777', 'y.yauricasa@terra.com.pe' );
insert into cliente values( '00020', 'ZEGARRA', 'GARCIA', 'FERNANDO MOISES', '10772365', 'LIMA', 'SAN ISIDRO', '936-45876', 'f.zegarra@hotmail.com' );

-- ============================
-- Tabla: cuenta
-- ============================
insert into cuenta values('00200001','01','002','0001','00008',7000,'20220105','ACTIVO',15,'123456');
insert into cuenta values('00200002','01','002','0001','00001',6800,'20220109','ACTIVO',3,'123456');
insert into cuenta values('00200003','02','002','0001','00007',6000,'20220111','ACTIVO',6,'123456');
insert into cuenta values('00100001','01','001','0004','00005',6900,'20220106','ACTIVO',7,'123456');
insert into cuenta values('00100002','02','001','0004','00005',4500,'20220108','ACTIVO',4,'123456');
insert into cuenta values('00300001','01','003','0002','00010',0,'20220107','CANCELADO',3,'123456');

-- ============================
-- Tabla: movimiento
-- ============================
insert into movimiento values('00100002',01,'20220108','0004','001',1800,null);
insert into movimiento values('00100002',02,'20220125','0004','004',1000,null);
insert into movimiento values('00100002',03,'20220213','0004','003',2200,null);
insert into movimiento values('00100002',04,'20220308','0004','003',1500,null);

insert into movimiento values('00100001',01,'20220106','0004','001',2800,null);
insert into movimiento values('00100001',02,'20220115','0004','003',3200,null);
insert into movimiento values('00100001',03,'20220120','0004','004',800,null);
insert into movimiento values('00100001',04,'20220214','0004','003',2000,null);
insert into movimiento values('00100001',05,'20220225','0004','004',500,null);
insert into movimiento values('00100001',06,'20220303','0004','004',800,null);
insert into movimiento values('00100001',07,'20220315','0004','003',1000,null);

insert into movimiento values('00200003',01,'20220111','0001','001',2500,null);
insert into movimiento values('00200003',02,'20220117','0001','003',1500,null);
insert into movimiento values('00200003',03,'20220120','0001','004',500,null);
insert into movimiento values('00200003',04,'20220209','0001','004',500,null);
insert into movimiento values('00200003',05,'20220225','0001','003',3500,null);
insert into movimiento values('00200003',06,'20220311','0001','004',500,null);

insert into movimiento values('00200002',01,'20220109','0001','001',3800,null);
insert into movimiento values('00200002',02,'20220120','0001','003',4200,null);
insert into movimiento values('00200002',03,'20220306','0001','004',1200,null);

insert into movimiento values('00200001',01,'20220105','0001','001',5000,null);
insert into movimiento values('00200001',02,'20220107','0001','003',4000,null);
insert into movimiento values('00200001',03,'20220109','0001','004',2000,null);
insert into movimiento values('00200001',04,'20220111','0001','003',1000,null);
insert into movimiento values('00200001',05,'20220113','0001','003',2000,null);
insert into movimiento values('00200001',06,'20220115','0001','004',4000,null);
insert into movimiento values('00200001',07,'20220119','0001','003',2000,null);
insert into movimiento values('00200001',08,'20220121','0001','004',3000,null);
insert into movimiento values('00200001',09,'20220123','0001','003',7000,null);
insert into movimiento values('00200001',10,'20220127','0001','004',1000,null);
insert into movimiento values('00200001',11,'20220130','0001','004',3000,null);
insert into movimiento values('00200001',12,'20220204','0001','003',2000,null);
insert into movimiento values('00200001',13,'20220208','0001','004',4000,null);
insert into movimiento values('00200001',14,'20220213','0001','003',2000,null);
insert into movimiento values('00200001',15,'20220219','0001','004',1000,null);

insert into movimiento values('00300001',01,'20220107','0002','001',5600,null);
insert into movimiento values('00300001',02,'20220118','0002','003',1400,null);
insert into movimiento values('00300001',03,'20220125','0002','002',7000,null);

-- ============================
-- Tabla: contador
-- ============================
insert into contador values( 'Moneda', 2, 2 );
insert into contador values( 'TipoMovimiento', 10, 3 );
insert into contador values( 'Sucursal', 7, 3 );
insert into contador values( 'Empleado', 15, 4 );
insert into contador values( 'Asignado', 13, 6 );
insert into contador values( 'Parametro', 2, 3 );
insert into contador values( 'Cliente', 20, 5 );

COMMIT TRANSACTION;
GO


-- =============================================================================
-- MASHUP (tablas mash_*)
-- Usuarios de demostración (en la base solo se guarda el hash BCrypt):
--   jperez  / Cliente123*   CLIENTE
--   mlopez  / Maria123*     CLIENTE
--   admin   / Admin123*     ADMIN
--   monster / monster9      CLIENTE
-- Los identificadores se cargan explícitos (IDENTITY_INSERT) porque los datos
-- se referencian entre sí; los movimientos y las agencias usan el IDENTITY.
-- =============================================================================

USE eurekabank_tg24;
GO

SET NOCOUNT ON;
SET XACT_ABORT ON;
BEGIN TRANSACTION;

-- 1-3: personas. 4-5: titulares comerciales (sin usuario).
SET IDENTITY_INSERT mash_clientes ON;
INSERT INTO mash_clientes (id_cliente, identificacion, nombre, apellido, correo, telefono) VALUES
(1, '1712345678',    N'Juan',          N'Pérez',      'juan@gmail.com',              '0991234567'),
(2, '1723456789',    N'María',         N'López',      'maria.lopez@example.com',     '0987654321'),
(3, '1700000001',    N'Administrador', N'EurekaBank', 'admin@eurekabank.example',    '022000000'),
(4, '1799999999001', N'Supermercado',  N'Los Andes',  'pagos@losandes.example',      '022345678'),
(5, '1788888888001', N'Farmacia',      N'La Salud',   'pagos@lasalud.example',       '022456789'),
(6, '1755555555',    N'Usuario',       N'Monster',    'monster@eurekabank.example',  '0999999999');
SET IDENTITY_INSERT mash_clientes OFF;

SET IDENTITY_INSERT mash_usuarios ON;
INSERT INTO mash_usuarios (id_usuario, id_cliente, username, password_hash, rol, activo) VALUES
(1, 1, 'jperez',  '$2a$12$JqLaL7cscqagGzkGYPQ1nej63G4uMtsIGvy6q0S/E9AqWuWbWN8TW', 'CLIENTE', 1),
(2, 2, 'mlopez',  '$2a$12$.2oEdCMQPdDzOwRzHYljIOEpdurKFEa/fzD8Td9W5ANiqEuEq2aVq', 'CLIENTE', 1),
(3, 3, 'admin',   '$2a$12$OgMNHbL5KW0t02jLddFHCeLLzJIXDuaYfunVOauADF6.u7pvCMy.6', 'ADMIN',   1),
(4, 6, 'monster', '$2a$12$.Fo0FtH7FKXCl.u9r1oiLuGHoHSVglO18szCv9fUigAiBKGT6KeIW', 'CLIENTE', 1);
SET IDENTITY_INSERT mash_usuarios OFF;

-- Cuenta 2: inactiva (CP08). Cuenta 3: ajena a Juan (QR08).
-- Cuenta 4: en EUR, para probar monedas diferentes (QR12).
SET IDENTITY_INSERT mash_cuentas ON;
INSERT INTO mash_cuentas (id_cuenta, id_cliente, numero_cuenta, tipo, saldo, moneda, estado) VALUES
(1, 1, '22000012345', 'AHORROS',   2500.00, 'USD', 'ACTIVA'),
(2, 1, '22000067890', 'CORRIENTE',  150.00, 'USD', 'INACTIVA'),
(3, 2, '22000054321', 'AHORROS',    300.00, 'USD', 'ACTIVA'),
(4, 1, '22000099999', 'AHORROS',    500.00, 'EUR', 'ACTIVA'),
(5, 4, '99000012345', 'COMERCIAL', 1000.00, 'USD', 'ACTIVA'),
(6, 5, '99000054321', 'COMERCIAL',    0.00, 'USD', 'ACTIVA'),
(7, 6, '22000011111', 'AHORROS',   1000.00, 'USD', 'ACTIVA');
SET IDENTITY_INSERT mash_cuentas OFF;

INSERT INTO mash_movimientos (id_cuenta, tipo, valor, descripcion, saldo_resultante) VALUES
(1, 'DEPOSITO', 2500.00, N'Depósito inicial de prueba', 2500.00),
(2, 'DEPOSITO',  150.00, N'Depósito inicial de prueba',  150.00),
(3, 'DEPOSITO',  300.00, N'Depósito inicial de prueba',  300.00),
(4, 'DEPOSITO',  500.00, N'Depósito inicial de prueba',  500.00),
(5, 'DEPOSITO', 1000.00, N'Depósito inicial de prueba', 1000.00),
(7, 'DEPOSITO', 1000.00, N'Depósito inicial de prueba', 1000.00);

SET IDENTITY_INSERT mash_establecimientos ON;
INSERT INTO mash_establecimientos
(id_establecimiento, nombre, ruc, direccion, telefono, correo, id_cuenta_receptora, estado) VALUES
(1, N'Supermercado Los Andes', '1799999999001', N'Av. Principal y Calle Central',
    '022345678', 'pagos@losandes.example', 5, 'ACTIVO'),
(2, N'Farmacia La Salud',      '1788888888001', N'Calle Secundaria 123',
    '022456789', 'pagos@lasalud.example',  6, 'INACTIVO');
SET IDENTITY_INSERT mash_establecimientos OFF;

-- Contenido del QR: EUREKABANK|PAY|<token>
-- QR inexistente (QR02): usar cualquier otro UUID.
SET IDENTITY_INSERT mash_codigos_qr ON;
INSERT INTO mash_codigos_qr (id_qr, id_establecimiento, token, estado, fecha_expiracion) VALUES
(1, 1, 'a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0', 'ACTIVO',   NULL),                  -- válido (QR01)
(2, 1, 'b7c2e914-5d3a-4f08-9b6e-1a2c3d4e5f60', 'INACTIVO', NULL),                  -- inactivo (QR03)
(3, 1, 'c9d4f126-7e5b-4a19-8c7f-2b3d4e5f6a71', 'ACTIVO',   '2020-01-01T00:00:00'), -- expirado (QR04)
(4, 2, 'd1e6a338-9f7c-4b2a-9d80-3c4e5f6a7b82', 'ACTIVO',   NULL);                  -- comercio inactivo (QR11)
SET IDENTITY_INSERT mash_codigos_qr OFF;

-- Coordenadas ilustrativas (no son sucursales reales).
-- AGE008: inactiva (MAP04). AGE099: latitud inválida (MAP12).
INSERT INTO mash_agencias
(codigo, nombre, direccion, ciudad, provincia, telefono, correo,
 latitud, longitud, horario, servicios, estado) VALUES
('AGE001', N'Agencia EurekaBank Centro',    N'Centro Histórico de Quito', N'Quito', N'Pichincha',
 '022345678', 'centro@eurekabank.example',     -0.2201640, -78.5123270,
 N'Lunes a viernes 09:00-17:00', N'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
('AGE002', N'Agencia EurekaBank Norte',     N'Sector norte de Quito', N'Quito', N'Pichincha',
 '022345679', 'norte@eurekabank.example',      -0.1518200, -78.4841200,
 N'Lunes a viernes 09:00-17:00', N'Cajeros, depósitos, retiros, atención al cliente', 'ACTIVA'),
('AGE003', N'Agencia EurekaBank Valle',     N'Valle de Los Chillos', N'Quito', N'Pichincha',
 '022345680', 'valle@eurekabank.example',      -0.2920000, -78.4590000,
 N'Lunes a viernes 09:00-17:00', N'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
('AGE004', N'Agencia EurekaBank Sangolquí', N'Centro de Sangolquí', N'Sangolquí', N'Pichincha',
 '022345681', 'sangolqui@eurekabank.example',  -0.3344000, -78.4475000,
 N'Lunes a sábado 09:00-16:00', N'Cajeros, depósitos, retiros', 'ACTIVA'),
('AGE005', N'Agencia EurekaBank Guayaquil', N'Av. 9 de Octubre', N'Guayaquil', N'Guayas',
 '042345682', 'guayaquil@eurekabank.example',  -2.1900000, -79.8875000,
 N'Lunes a viernes 09:00-17:00', N'Cajeros, depósitos, retiros, créditos', 'ACTIVA'),
('AGE006', N'Agencia EurekaBank Cuenca',    N'Parque Calderón', N'Cuenca', N'Azuay',
 '072345683', 'cuenca@eurekabank.example',     -2.8974000, -79.0045000,
 N'Lunes a viernes 09:00-17:00', N'Cajeros, depósitos, atención al cliente', 'ACTIVA'),
('AGE007', N'Agencia EurekaBank Ambato',    N'Parque Montalvo', N'Ambato', N'Tungurahua',
 '032345684', 'ambato@eurekabank.example',     -1.2417000, -78.6285000,
 N'Lunes a viernes 09:00-17:00', N'Cajeros, depósitos, retiros', 'ACTIVA'),
('AGE008', N'Agencia EurekaBank Sur',       N'Sector sur de Quito', N'Quito', N'Pichincha',
 '022345685', 'sur@eurekabank.example',        -0.2850000, -78.5450000,
 N'Cerrada temporalmente', N'Sin servicios', 'INACTIVA'),
('AGE099', N'Agencia de prueba sin coordenadas válidas', N'Sin dirección real', N'Quito', N'Pichincha',
 NULL, NULL,                                  999.0000000, -78.5000000,
 NULL, NULL, 'ACTIVA');

COMMIT TRANSACTION;
GO
