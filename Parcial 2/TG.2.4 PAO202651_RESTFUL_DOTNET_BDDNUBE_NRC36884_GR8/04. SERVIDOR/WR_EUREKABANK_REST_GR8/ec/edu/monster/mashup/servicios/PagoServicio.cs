using System.Text.RegularExpressions;
using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

public partial class PagoServicio(ICodigoQRRepositorio codigos, ICuentaMashupRepositorio cuentas,
    IMovimientoMashupRepositorio movimientos, IPagoRepositorio pagos, ITransaccionalMashup transaccional,
    TimeProvider reloj)
{
    public const string TokenInvalido = "Código QR no válido";
    public const string QrInexistente = "El código QR no existe";
    public const string QrInactivo = "El código QR está inactivo";
    public const string QrExpirado = "El código QR ha expirado";
    public const string ComercioInactivo = "El establecimiento no está activo";
    public const string CuentaAjena = "La cuenta de origen no existe";
    public const string MismaCuenta = "Las cuentas de origen y destino no pueden ser la misma";
    public const string CuentaInactiva = "La cuenta de origen no está activa";
    public const string ReceptoraNoDisponible = "La cuenta del establecimiento no está disponible";
    public const string MonedaDistinta = "Las monedas de las cuentas no coinciden";
    public const string MonedaNoHabilitada = "Solo se permiten pagos en USD";
    public const string SolicitudUsada = "Esta solicitud de pago ya fue utilizada";
    public const int LongitudClave = 64;
    private const string Moneda = "USD";

    [GeneratedRegex(@"^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\z")]
    private static partial Regex Uuid();

    /// <summary>Acepta el contenido completo del QR o solo su token.</summary>
    public static string LeerToken(string? texto)
    {
        string token = texto?.Trim() ?? "";
        if (token.StartsWith(ContenidoQR.Prefijo, StringComparison.Ordinal))
        {
            token = token[ContenidoQR.Prefijo.Length..];
        }
        token = token.ToLowerInvariant();
        return Uuid().IsMatch(token) ? token : throw new ExcepcionNegocio(TipoError.Validacion, TokenInvalido);
    }

    public Establecimiento Identificar(string token) =>
        transaccional.Ejecutar(contexto => CodigoUtilizable(contexto, token).Establecimiento!);

    /// <summary>
    /// Debita al cliente y acredita al comercio en una sola transacción. Repetir la misma clave de
    /// idempotencia devuelve la referencia del pago ya hecho.
    /// </summary>
    public string Pagar(long idCliente, long? idCuenta, string token, decimal importe, string clave)
    {
        CuentaMashupServicio.ValidarValor(importe);
        if (idCuenta is not long id)
        {
            throw new ExcepcionNegocio(TipoError.NoEncontrado, CuentaAjena);
        }
        try
        {
            return transaccional.Ejecutar(contexto =>
                pagos.BuscarPorClave(contexto, clave) is Pago previo
                    ? Repetido(previo, idCliente, id, importe)
                    : Procesar(contexto, idCliente, id, token, importe, clave));
        }
        catch (ExcepcionDuplicado)
        {
            // Dos envíos simultáneos: la restricción única dejó pasar solo uno.
            string? referencia = transaccional.Ejecutar(contexto =>
                pagos.BuscarPorClave(contexto, clave) is Pago previo
                    ? Repetido(previo, idCliente, id, importe)
                    : null);
            if (referencia is null)
            {
                throw;
            }
            return referencia;
        }
    }

    public Pago Comprobante(long idCliente, string? referencia)
    {
        Pago? pago = pagos.BuscarPorReferencia(idCliente, referencia ?? "");
        return pago?.Estado == Pago.Confirmado
            ? pago
            : throw new ExcepcionNegocio(TipoError.NoEncontrado, "El comprobante no está disponible");
    }

    public IReadOnlyList<Pago> Historial(long idCliente) => pagos.ListarPorCliente(idCliente);

    private static string Repetido(Pago previo, long idCliente, long idCuenta, decimal importe) =>
        previo.IdCliente == idCliente && previo.IdCuentaOrigen == idCuenta && previo.Importe == importe
            ? previo.Referencia
            : throw new ExcepcionNegocio(TipoError.Conflicto, SolicitudUsada);

    private string Procesar(MashupDbContext contexto, long idCliente, long idCuenta, string token, decimal importe,
        string clave)
    {
        CodigoQR codigo = CodigoUtilizable(contexto, token);
        Establecimiento comercio = codigo.Establecimiento!;
        long idDestino = comercio.IdCuentaReceptora;
        if (idCuenta == idDestino)
        {
            throw new ExcepcionNegocio(MismaCuenta);
        }
        // Bloqueo en orden ascendente para que dos pagos cruzados no se bloqueen entre sí.
        Cuenta? primera = cuentas.BuscarParaActualizar(contexto, Math.Min(idCuenta, idDestino));
        Cuenta? segunda = cuentas.BuscarParaActualizar(contexto, Math.Max(idCuenta, idDestino));
        bool origenPrimero = idCuenta < idDestino;
        Cuenta? origen = origenPrimero ? primera : segunda;
        if (origen is null || origen.IdCliente != idCliente)
        {
            throw new ExcepcionNegocio(TipoError.NoEncontrado, CuentaAjena);
        }
        Cuenta destino = (origenPrimero ? segunda : primera)
            ?? throw new ExcepcionNegocio(ReceptoraNoDisponible);
        ValidarCuentas(origen, destino);

        decimal saldoOrigen = CuentaMashupServicio.CalcularSaldo(origen.Saldo, importe, TipoMovimiento.PagoQrSalida);
        decimal saldoDestino = CuentaMashupServicio.CalcularSaldo(destino.Saldo, importe, TipoMovimiento.PagoQrEntrada);
        origen.Saldo = saldoOrigen;
        destino.Saldo = saldoDestino;
        DateTime ahora = Ahora();
        string referencia = "EB-" + Guid.NewGuid();
        pagos.Guardar(contexto, new Pago
        {
            Referencia = referencia,
            IdCliente = idCliente,
            IdCuentaOrigen = origen.IdCuenta,
            IdEstablecimiento = comercio.IdEstablecimiento,
            IdQR = codigo.IdQR,
            Importe = importe,
            Moneda = origen.Moneda,
            Estado = Pago.Confirmado,
            ClaveIdempotencia = clave,
            FechaPago = ahora,
            FechaCreacion = ahora
        });
        Anotar(contexto, origen, TipoMovimiento.PagoQrSalida, importe, "Pago QR a " + comercio.Nombre, ahora);
        Anotar(contexto, destino, TipoMovimiento.PagoQrEntrada, importe, "Pago recibido: " + referencia, ahora);
        return referencia;
    }

    private void Anotar(MashupDbContext contexto, Cuenta cuenta, string tipo, decimal valor, string descripcion,
        DateTime fecha) =>
        movimientos.Guardar(contexto, new Movimiento
        {
            IdCuenta = cuenta.IdCuenta,
            Tipo = tipo,
            Valor = valor,
            Fecha = fecha,
            Descripcion = descripcion,
            SaldoResultante = cuenta.Saldo
        });

    private CodigoQR CodigoUtilizable(MashupDbContext contexto, string token)
    {
        CodigoQR codigo = codigos.BuscarPorToken(contexto, token)
            ?? throw new ExcepcionNegocio(TipoError.NoEncontrado, QrInexistente);
        if (codigo.Estado != CodigoQR.Activo)
        {
            throw new ExcepcionNegocio(QrInactivo);
        }
        if (codigo.FechaExpiracion <= Ahora())
        {
            throw new ExcepcionNegocio(QrExpirado);
        }
        if (codigo.Establecimiento!.Estado != Establecimiento.Activo)
        {
            throw new ExcepcionNegocio(ComercioInactivo);
        }
        return codigo;
    }

    private static void ValidarCuentas(Cuenta origen, Cuenta destino)
    {
        string? error =
            origen.Estado != Cuenta.Activa ? CuentaInactiva
            : destino.Estado != Cuenta.Activa ? ReceptoraNoDisponible
            : origen.Moneda != destino.Moneda ? MonedaDistinta
            : origen.Moneda != Moneda ? MonedaNoHabilitada
            : null;
        if (error is not null)
        {
            throw new ExcepcionNegocio(error);
        }
    }

    private DateTime Ahora() => reloj.GetLocalNow().DateTime;
}
