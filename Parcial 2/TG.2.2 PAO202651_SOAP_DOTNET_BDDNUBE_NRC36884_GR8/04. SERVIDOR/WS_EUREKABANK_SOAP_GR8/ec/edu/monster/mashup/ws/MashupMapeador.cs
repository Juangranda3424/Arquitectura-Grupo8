using ec.edu.monster.dto;
using ec.edu.monster.mashup.dto;
using ec.edu.monster.mashup.ws.contrato;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.mashup.ws;

/// <summary>
/// Convierte el Resultado del controlador en los tipos del contrato: copia la envoltura y, solo si hubo éxito,
/// los datos.
/// </summary>
public static class MashupMapeador
{
    private static TRespuesta Envolver<TRespuesta, TDatos>(Resultado<TDatos> resultado, Action<TRespuesta, TDatos> cargar)
        where TRespuesta : RespuestaBase, new()
    {
        var respuesta = new TRespuesta();
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        if (resultado.Datos is not null)
        {
            cargar(respuesta, resultado.Datos);
        }
        return respuesta;
    }

    public static RespuestaMashupSesion ARespuestaSesion(Resultado<Sesion> resultado) =>
        Envolver<RespuestaMashupSesion, Sesion>(resultado, (r, d) => r.CargarDatos(
            d.ClienteId, d.Nombre, d.Rol));

    public static RespuestaMashupPerfil ARespuestaPerfil(Resultado<Perfil> resultado) =>
        Envolver<RespuestaMashupPerfil, Perfil>(resultado, (r, d) => r.CargarDatos(
            d.NombreCompleto, d.Identificacion, d.Correo, d.Telefono));

    public static RespuestaMashupOperacion ARespuestaOperacion(Resultado<Operacion> resultado) =>
        Envolver<RespuestaMashupOperacion, Operacion>(resultado, (r, d) => r.CargarDatos(
            d.Tipo, d.Valor, d.SaldoAnterior, d.SaldoNuevo, d.NumeroCuenta, d.Moneda));

    public static RespuestaMashupConversion ARespuestaConversion(Resultado<ConversionDato> resultado) =>
        Envolver<RespuestaMashupConversion, ConversionDato>(resultado, (r, d) => r.CargarDatos(
            d.Importe, d.Origen, d.Destino, d.Tasa, d.Fecha, d.Resultado));

    public static RespuestaMashupQr ARespuestaQr(Resultado<Qr> resultado) =>
        Envolver<RespuestaMashupQr, Qr>(resultado, (r, d) => r.CargarDatos(
            d.IdQR, d.Contenido, d.ImagenBase64));

    public static RespuestaMashupDatosComercio ARespuestaDatosComercio(Resultado<DatosComercio> resultado) =>
        Envolver<RespuestaMashupDatosComercio, DatosComercio>(resultado, (r, d) => r.CargarDatos(
            d.Nombre, d.Ruc, d.Direccion));

    public static RespuestaMashupReferencia ARespuestaReferencia(Resultado<Referencia> resultado) =>
        Envolver<RespuestaMashupReferencia, Referencia>(resultado, (r, d) => r.CargarDatos(
            d.Valor));

    public static RespuestaMashupPago ARespuestaPago(Resultado<PagoDato> resultado) =>
        Envolver<RespuestaMashupPago, PagoDato>(resultado, (r, d) => r.CargarDatos(
            d.Referencia, d.Cliente, d.Comercio, d.Importe, d.Moneda, d.CuentaOrigen, d.Estado, d.Fecha));

    public static RespuestaMashupCuentas ARespuestaCuentas(Resultado<List<CuentaDato>> resultado) =>
        Envolver<RespuestaMashupCuentas, List<CuentaDato>>(resultado, (r, datos) => r.Cuentas.AddRange(datos.Select(d =>
            new MashupCuenta(d.Id, d.Numero, d.Tipo, d.Saldo, d.Moneda, d.Estado))));

    public static RespuestaMashupMovimientos ARespuestaMovimientos(Resultado<List<MovimientoDato>> resultado) =>
        Envolver<RespuestaMashupMovimientos, List<MovimientoDato>>(resultado, (r, datos) => r.Movimientos.AddRange(datos.Select(d =>
            new MashupMovimiento(d.Fecha, d.Tipo, d.Valor, d.Descripcion, d.SaldoResultante))));

    public static RespuestaMashupComercios ARespuestaComercios(Resultado<List<ComercioDato>> resultado) =>
        Envolver<RespuestaMashupComercios, List<ComercioDato>>(resultado, (r, datos) => r.Comercios.AddRange(datos.Select(d =>
            new MashupComercio(d.Id, d.Nombre, d.Ruc, d.NumeroCuenta, d.Estado, d.IdQR, d.Token))));

    public static RespuestaMashupAgencias ARespuestaAgencias(Resultado<List<AgenciaDato>> resultado) =>
        Envolver<RespuestaMashupAgencias, List<AgenciaDato>>(resultado, (r, datos) => r.Agencias.AddRange(datos.Select(d =>
            new MashupAgencia(d.Id, d.Codigo, d.Nombre, d.Direccion, d.Ciudad, d.Provincia, d.Telefono, d.Horario, d.Servicios, d.Latitud, d.Longitud))));

    public static RespuestaMashupPagos ARespuestaPagos(Resultado<List<PagoDato>> resultado) =>
        Envolver<RespuestaMashupPagos, List<PagoDato>>(resultado, (r, datos) => r.Pagos.AddRange(datos.Select(d =>
            new MashupPago(d.Referencia, d.Cliente, d.Comercio, d.Importe, d.Moneda, d.CuentaOrigen, d.Estado, d.Fecha))));
}
