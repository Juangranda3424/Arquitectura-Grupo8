using System.Globalization;
using System.Security.Cryptography;
using System.Text.RegularExpressions;
using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

/// <summary>Texto que lleva el código QR: un prefijo y el token del comercio.</summary>
public static class ContenidoQR
{
    public const string Prefijo = "EUREKABANK|PAY|";

    public static string De(string token) => Prefijo + token;
}

public partial class EstablecimientoServicio(IEstablecimientoRepositorio establecimientos,
    ICodigoQRRepositorio codigos, ITransaccionalMashup transaccional, TimeProvider reloj)
{
    public const string RucInvalido = "El RUC debe tener 13 dígitos";
    public const string RucRepetido = "Ya existe un titular registrado con ese RUC";
    public const string CorreoInvalido = "Ingrese un correo válido de máximo 120 caracteres";
    public const string CorreoRepetido = "Ya existe un titular registrado con ese correo";
    public const string TelefonoInvalido = "El teléfono debe tener entre 7 y 15 dígitos";
    public const string RegistroRepetido = "Los datos coinciden con un registro existente";

    [GeneratedRegex(@"^[0-9]{13}\z")]
    private static partial Regex Ruc();

    [GeneratedRegex(@"^[0-9]{7,15}\z")]
    private static partial Regex Telefono();

    [GeneratedRegex(@"^[^@\s]+@[^@\s]+\.[^@\s]+\z")]
    private static partial Regex Correo();

    public IReadOnlyList<ComercioResumen> Listar()
    {
        // Si un comercio tiene varios códigos vigentes, queda el más reciente.
        var vigentes = codigos.ListarVigentes(Ahora())
            .GroupBy(q => q.IdEstablecimiento)
            .ToDictionary(g => g.Key, g => g.Last());
        return establecimientos.Listar().Select(e =>
        {
            CodigoQR? qr = e.Estado == Establecimiento.Activo
                ? vigentes.GetValueOrDefault(e.IdEstablecimiento)
                : null;
            return new ComercioResumen(e.IdEstablecimiento, e.Nombre, e.Ruc, e.CuentaReceptora!.NumeroCuenta,
                e.Estado, qr?.IdQR, qr?.Token);
        }).ToList();
    }

    public void Registrar(SolicitudComercio solicitud)
    {
        // El nombre se limita a 80 porque también es el nombre del titular.
        string nombre = Obligatorio(solicitud.Nombre, "nombre", 80);
        string ruc = Obligatorio(solicitud.Ruc, "RUC", 13);
        string direccion = Obligatorio(solicitud.Direccion, "dirección", 200);
        string correo = solicitud.Correo?.Trim() ?? "";
        string telefono = solicitud.Telefono?.Trim() ?? "";
        if (!Ruc().IsMatch(ruc))
        {
            throw Invalido(RucInvalido);
        }
        if (correo.Length > 120 || !Correo().IsMatch(correo))
        {
            throw Invalido(CorreoInvalido);
        }
        if (telefono.Length > 0 && !Telefono().IsMatch(telefono))
        {
            throw Invalido(TelefonoInvalido);
        }
        try
        {
            transaccional.Ejecutar(contexto =>
            {
                Crear(contexto, nombre, ruc, direccion, telefono.Length == 0 ? null : telefono, correo);
                return true;
            });
        }
        catch (ExcepcionDuplicado)
        {
            // Otro registro simultáneo ganó entre la comprobación y la inserción.
            throw new ExcepcionNegocio(TipoError.Conflicto, RegistroRepetido);
        }
    }

    private void Crear(MashupDbContext contexto, string nombre, string ruc, string direccion, string? telefono,
        string correo)
    {
        if (establecimientos.ExisteRuc(contexto, ruc))
        {
            throw new ExcepcionNegocio(TipoError.Conflicto, RucRepetido);
        }
        if (establecimientos.ExisteCorreo(contexto, correo))
        {
            throw new ExcepcionNegocio(TipoError.Conflicto, CorreoRepetido);
        }
        establecimientos.Guardar(contexto, new Establecimiento
        {
            Nombre = nombre,
            Ruc = ruc,
            Direccion = direccion,
            Telefono = telefono,
            Correo = correo,
            Estado = Establecimiento.Activo,
            FechaRegistro = Ahora(),
            CuentaReceptora = new Cuenta
            {
                NumeroCuenta = NumeroDisponible(contexto),
                Tipo = "COMERCIAL",
                Saldo = 0m,
                Moneda = "USD",
                Estado = Cuenta.Activa,
                Cliente = new Cliente
                {
                    Identificacion = ruc,
                    Nombre = nombre,
                    Apellido = "Comercio",
                    Correo = correo,
                    Telefono = telefono
                }
            }
        });
    }

    private string NumeroDisponible(MashupDbContext contexto)
    {
        string numero;
        do
        {
            numero = "99" + RandomNumberGenerator.GetInt32(1_000_000_000).ToString("D9", CultureInfo.InvariantCulture);
        } while (establecimientos.ExisteNumeroCuenta(contexto, numero));
        return numero;
    }

    private static string Obligatorio(string? valor, string campo, int maximo)
    {
        string texto = valor?.Trim() ?? "";
        if (texto.Length == 0)
        {
            throw Invalido($"El campo {campo} es obligatorio");
        }
        return texto.Length <= maximo ? texto : throw Invalido($"El campo {campo} admite máximo {maximo} caracteres");
    }

    private static ExcepcionNegocio Invalido(string mensaje) => new(TipoError.Validacion, mensaje);

    private DateTime Ahora() => reloj.GetLocalNow().DateTime;
}

public class QRServicio(ICodigoQRRepositorio codigos, IEstablecimientoRepositorio establecimientos,
    ITransaccionalMashup transaccional, TimeProvider reloj)
{
    public const string ComercioNoDisponible = "El comercio no está disponible";

    /// <summary>Devuelve el código vigente del comercio o crea uno.</summary>
    public long Generar(long? idComercio)
    {
        if (idComercio is not long id)
        {
            throw NoDisponible();
        }
        return transaccional.Ejecutar(contexto =>
        {
            Establecimiento? comercio = establecimientos.BuscarPorId(contexto, id);
            if (comercio is null || comercio.Estado != Establecimiento.Activo)
            {
                throw NoDisponible();
            }
            DateTime ahora = reloj.GetLocalNow().DateTime;
            CodigoQR? vigente = codigos.BuscarVigentePorComercio(contexto, id, ahora);
            if (vigente is not null)
            {
                return vigente.IdQR;
            }
            var codigo = new CodigoQR
            {
                IdEstablecimiento = id,
                Token = Guid.NewGuid().ToString(),
                Estado = CodigoQR.Activo,
                FechaCreacion = ahora
            };
            codigos.Guardar(contexto, codigo);
            return codigo.IdQR;
        });
    }

    /// <summary>Texto del código si está vigente y su comercio activo; si no, null.</summary>
    public string? Contenido(long? idQR)
    {
        CodigoQR? codigo = idQR is long id ? codigos.BuscarVigentePorId(id, reloj.GetLocalNow().DateTime) : null;
        return codigo?.Establecimiento?.Estado == Establecimiento.Activo ? ContenidoQR.De(codigo.Token) : null;
    }

    private static ExcepcionNegocio NoDisponible() => new(TipoError.NoEncontrado, ComercioNoDisponible);
}
