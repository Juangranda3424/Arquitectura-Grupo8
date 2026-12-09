namespace ec.edu.monster.mashup.dto;

// Datos que devuelve el controlador del Mashup: importes y fechas ya en texto. No conocen cómo se serializan.

public record Sesion(string ClienteId, string Nombre, string Rol);

public record Perfil(string NombreCompleto, string Identificacion, string Correo, string? Telefono);

public record CuentaDato(string Id, string Numero, string Tipo, string Saldo, string Moneda, string Estado);

public record MovimientoDato(string Fecha, string Tipo, string Valor, string? Descripcion, string SaldoResultante);

public record Operacion(string Tipo, string Valor, string SaldoAnterior, string SaldoNuevo, string NumeroCuenta, string Moneda);

public record ConversionDato(string Importe, string Origen, string Destino, string Tasa, string? Fecha, string Resultado);

public record AgenciaDato(string Id, string Codigo, string Nombre, string Direccion, string Ciudad, string Provincia, string? Telefono, string? Horario, string? Servicios, string Latitud, string Longitud);

public record ComercioDato(string Id, string Nombre, string Ruc, string NumeroCuenta, string Estado, string? IdQR, string? Token);

public record Qr(string IdQR, string Contenido, string ImagenBase64);

public record DatosComercio(string Nombre, string Ruc, string? Direccion);

public record Referencia(string Valor);

public record PagoDato(string Referencia, string Cliente, string Comercio, string Importe, string Moneda, string CuentaOrigen, string Estado, string? Fecha);
