using System.Text.Json.Serialization;
using ec.edu.monster.api.contrato;

namespace ec.edu.monster.mashup.api.contrato;

/// <summary>Envoltura del Mashup: la misma de la ventanilla más los datos.</summary>
public class RespuestaMashup : RespuestaBase
{
    [JsonPropertyName("datos")] public object? Datos { get; set; }
}

public record Sesion(
    [property: JsonPropertyName("clienteId")] string ClienteId,
    [property: JsonPropertyName("nombre")] string Nombre,
    [property: JsonPropertyName("rol")] string Rol);

public record Perfil(
    [property: JsonPropertyName("nombreCompleto")] string NombreCompleto,
    [property: JsonPropertyName("identificacion")] string Identificacion,
    [property: JsonPropertyName("correo")] string Correo,
    [property: JsonPropertyName("telefono")] string? Telefono);

public record CuentaContrato(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("numero")] string Numero,
    [property: JsonPropertyName("tipo")] string Tipo,
    [property: JsonPropertyName("saldo")] string Saldo,
    [property: JsonPropertyName("moneda")] string Moneda,
    [property: JsonPropertyName("estado")] string Estado);

public record MovimientoContrato(
    [property: JsonPropertyName("fecha")] string Fecha,
    [property: JsonPropertyName("tipo")] string Tipo,
    [property: JsonPropertyName("valor")] string Valor,
    [property: JsonPropertyName("descripcion")] string? Descripcion,
    [property: JsonPropertyName("saldoResultante")] string SaldoResultante);

public record Operacion(
    [property: JsonPropertyName("tipo")] string Tipo,
    [property: JsonPropertyName("valor")] string Valor,
    [property: JsonPropertyName("saldoAnterior")] string SaldoAnterior,
    [property: JsonPropertyName("saldoNuevo")] string SaldoNuevo,
    [property: JsonPropertyName("numeroCuenta")] string NumeroCuenta,
    [property: JsonPropertyName("moneda")] string Moneda);

public record ConversionContrato(
    [property: JsonPropertyName("importe")] string Importe,
    [property: JsonPropertyName("origen")] string Origen,
    [property: JsonPropertyName("destino")] string Destino,
    [property: JsonPropertyName("tasa")] string Tasa,
    [property: JsonPropertyName("fecha")] string? Fecha,
    [property: JsonPropertyName("resultado")] string Resultado);

public record AgenciaContrato(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("codigo")] string Codigo,
    [property: JsonPropertyName("nombre")] string Nombre,
    [property: JsonPropertyName("direccion")] string Direccion,
    [property: JsonPropertyName("ciudad")] string Ciudad,
    [property: JsonPropertyName("provincia")] string Provincia,
    [property: JsonPropertyName("telefono")] string? Telefono,
    [property: JsonPropertyName("horario")] string? Horario,
    [property: JsonPropertyName("servicios")] string? Servicios,
    [property: JsonPropertyName("latitud")] string Latitud,
    [property: JsonPropertyName("longitud")] string Longitud);

public record ComercioContrato(
    [property: JsonPropertyName("id")] string Id,
    [property: JsonPropertyName("nombre")] string Nombre,
    [property: JsonPropertyName("ruc")] string Ruc,
    [property: JsonPropertyName("numeroCuenta")] string NumeroCuenta,
    [property: JsonPropertyName("estado")] string Estado,
    [property: JsonPropertyName("idQR")] string? IdQR,
    [property: JsonPropertyName("token")] string? Token);

public record QrContrato(
    [property: JsonPropertyName("idQR")] string IdQR,
    [property: JsonPropertyName("contenido")] string Contenido,
    [property: JsonPropertyName("imagenBase64")] string ImagenBase64);

public record DatosComercioContrato(
    [property: JsonPropertyName("nombre")] string Nombre,
    [property: JsonPropertyName("ruc")] string Ruc,
    [property: JsonPropertyName("direccion")] string? Direccion);

public record ReferenciaContrato([property: JsonPropertyName("referencia")] string Referencia);

public record PagoContrato(
    [property: JsonPropertyName("referencia")] string Referencia,
    [property: JsonPropertyName("cliente")] string Cliente,
    [property: JsonPropertyName("comercio")] string Comercio,
    [property: JsonPropertyName("importe")] string Importe,
    [property: JsonPropertyName("moneda")] string Moneda,
    [property: JsonPropertyName("cuentaOrigen")] string CuentaOrigen,
    [property: JsonPropertyName("estado")] string Estado,
    [property: JsonPropertyName("fecha")] string? Fecha);
