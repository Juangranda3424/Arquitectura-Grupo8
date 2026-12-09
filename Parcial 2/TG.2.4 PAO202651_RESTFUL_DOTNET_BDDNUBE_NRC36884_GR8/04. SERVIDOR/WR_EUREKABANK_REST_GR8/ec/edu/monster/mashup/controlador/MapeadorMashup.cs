using System.Globalization;
using ec.edu.monster.mashup.api.contrato;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Convierte el modelo al contrato: importes y fechas viajan como texto.</summary>
public static class MapeadorMashup
{
    public static Sesion ASesion(UsuarioSesion u) => new(Texto(u.ClienteId), u.Nombre, u.Rol);

    public static Perfil APerfil(Cliente c) => new(c.NombreCompleto, c.Identificacion, c.Correo, c.Telefono);

    public static CuentaContrato ACuenta(Cuenta c) =>
        new(Texto(c.IdCuenta), c.NumeroCuenta, c.Tipo, Importe(c.Saldo), c.Moneda, c.Estado);

    public static MovimientoContrato AMovimiento(Movimiento m) =>
        new(Fecha(m.Fecha), m.Tipo, Importe(m.Valor), m.Descripcion, Importe(m.SaldoResultante));

    public static Operacion AOperacion(ResultadoOperacion r) =>
        new(r.Tipo, Importe(r.Valor), Importe(r.SaldoAnterior), Importe(r.SaldoNuevo), r.NumeroCuenta, r.Moneda);

    public static ConversionContrato AConversion(Conversion c) =>
        new(Importe(c.Importe), c.Origen, c.Destino, c.Tasa.ToString(CultureInfo.InvariantCulture),
            c.Fecha?.ToString("yyyy-MM-dd", CultureInfo.InvariantCulture), Importe(c.Resultado));

    public static AgenciaContrato AAgencia(Agencia a) =>
        new(Texto(a.IdAgencia), a.Codigo, a.Nombre, a.Direccion, a.Ciudad, a.Provincia, a.Telefono, a.Horario,
            a.Servicios, a.Latitud.ToString(CultureInfo.InvariantCulture),
            a.Longitud.ToString(CultureInfo.InvariantCulture));

    public static ComercioContrato AComercio(ComercioResumen c) =>
        new(Texto(c.Id), c.Nombre, c.Ruc, c.NumeroCuenta, c.Estado,
            c.IdQR is long id ? Texto(id) : null, c.Token);

    public static DatosComercioContrato ADatosComercio(Establecimiento e) => new(e.Nombre, e.Ruc, e.Direccion);

    public static PagoContrato APago(Pago p) =>
        new(p.Referencia, p.Cliente!.NombreCompleto, p.Establecimiento!.Nombre, Importe(p.Importe), p.Moneda,
            p.CuentaOrigen!.NumeroCuenta, p.Estado, p.FechaPago is DateTime f ? Fecha(f) : null);

    /// <summary>Importe con punto decimal y siempre dos decimales.</summary>
    public static string Importe(decimal valor) => valor.ToString("0.00", CultureInfo.InvariantCulture);

    public static string Fecha(DateTime fecha) =>
        fecha.ToString("yyyy-MM-dd'T'HH:mm:ss", CultureInfo.InvariantCulture);

    private static string Texto(long id) => id.ToString(CultureInfo.InvariantCulture);
}
