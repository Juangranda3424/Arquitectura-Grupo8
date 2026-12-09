using ec.edu.monster.dto;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Respuestas preparadas para las pruebas de los servicios y los controladores: el servidor no interviene.
/// </summary>
internal static class RespuestasFalsas
{
    public static R Ok<R>(R respuesta) where R : RespuestaBaseDto
    {
        respuesta.Estado = "OK";
        respuesta.Codigo = "200";
        respuesta.Mensaje = "Operación exitosa";
        return respuesta;
    }

    public static R Error<R>(R respuesta, string codigo, string mensaje) where R : RespuestaBaseDto
    {
        respuesta.Estado = "ERROR";
        respuesta.Codigo = codigo;
        respuesta.Mensaje = mensaje;
        return respuesta;
    }

    public static RespuestaLoginDto LoginOk() => Ok(new RespuestaLoginDto
    {
        CodigoEmpleado = "0001",
        Nombre = "Carlos Alberto",
        Paterno = "Romero",
        Materno = "Castillo",
        Usuario = "cromero"
    });

    public static RespuestaDepositoDto DepositoOk() => Ok(new RespuestaDepositoDto
    {
        CodigoCuenta = "00100001",
        Importe = "100.50",
        SaldoAnterior = "6900.00",
        SaldoNuevo = "7000.50",
        NumeroMovimiento = "8"
    });

    public static RespuestaRetiroDto RetiroOk() => Ok(new RespuestaRetiroDto
    {
        CodigoCuenta = "00100001",
        Importe = "50.00",
        SaldoAnterior = "7000.00",
        SaldoNuevo = "6950.00",
        NumeroMovimiento = "9"
    });

    public static RespuestaTransferenciaDto TransferenciaOk() => Ok(new RespuestaTransferenciaDto
    {
        CuentaOrigen = "00200001",
        CuentaDestino = "00200002",
        Importe = "200.00",
        SaldoAnteriorOrigen = "7000.00",
        SaldoNuevoOrigen = "6800.00",
        SaldoAnteriorDestino = "6800.00",
        SaldoNuevoDestino = "7000.00",
        NumeroMovimientoOrigen = "16",
        NumeroMovimientoDestino = "4"
    });

    public static MovimientoDetalleDto Movimiento(string numero, string fecha, string tipo, string accion,
        string importe, string? cuentaReferencia) => new()
    {
        CodigoCuenta = "00200001",
        NumeroMovimiento = numero,
        Fecha = fecha,
        TipoMovimiento = tipo,
        Accion = accion,
        Importe = importe,
        EmpleadoNombre = "Romero Carlos Alberto",
        CuentaReferencia = cuentaReferencia
    };
}
