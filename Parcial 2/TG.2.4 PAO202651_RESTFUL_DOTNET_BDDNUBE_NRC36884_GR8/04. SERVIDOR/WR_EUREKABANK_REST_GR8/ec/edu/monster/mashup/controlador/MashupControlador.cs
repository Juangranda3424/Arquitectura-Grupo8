using System.Globalization;
using ec.edu.monster.controlador;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.api.contrato;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.integracion;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Autentica cada operación, verifica el rol y traduce los errores de negocio.</summary>
public class MashupControlador(AutenticacionMashupServicio autenticacion, ClienteMashupServicio clientes,
    CuentaMashupServicio cuentas, ConversionServicio conversiones, AgenciaServicio agencias,
    EstablecimientoServicio establecimientos, QRServicio codigosQR, PagoServicio pagos,
    GeneradorQR generadorQR) : ControladorBase
{
    public Resultado<Sesion> Login(string? usuario, string? clave, string origen) =>
        Operar(() => MapeadorMashup.ASesion(autenticacion.Autenticar(usuario, clave, origen)));

    public Resultado<Perfil> Perfil(Acceso acceso) =>
        Operar(() => MapeadorMashup.APerfil(clientes.ObtenerPerfil(Autenticar(acceso).ClienteId)));

    public Resultado<List<CuentaContrato>> Cuentas(Acceso acceso) =>
        Operar(() => cuentas.Listar(Cliente(acceso).ClienteId).Select(MapeadorMashup.ACuenta).ToList());

    public Resultado<List<MovimientoContrato>> Movimientos(Acceso acceso, string? idCuenta) =>
        Operar(() => cuentas.Historial(Cliente(acceso).ClienteId, Id(idCuenta))
            .Select(MapeadorMashup.AMovimiento).ToList());

    public Resultado<Operacion> Depositar(Acceso acceso, string? idCuenta, string? valor) =>
        Operar(() =>
        {
            var usuario = Cliente(acceso);
            return MapeadorMashup.AOperacion(cuentas.Depositar(
                usuario.ClienteId, Id(idCuenta), CuentaMashupServicio.LeerValor(valor)));
        });

    public Resultado<Operacion> Retirar(Acceso acceso, string? idCuenta, string? valor) =>
        Operar(() =>
        {
            var usuario = Cliente(acceso);
            return MapeadorMashup.AOperacion(cuentas.Retirar(
                usuario.ClienteId, Id(idCuenta), CuentaMashupServicio.LeerValor(valor)));
        });

    public Resultado<ConversionContrato> Convertir(Acceso acceso, string? cuenta, string? importe,
        string? origen, string? destino) =>
        Operar(() =>
        {
            var usuario = Cliente(acceso);
            string? moneda = Moneda(destino);
            if (!string.IsNullOrWhiteSpace(cuenta))
            {
                long? id = Id(cuenta);
                var propia = cuentas.Listar(usuario.ClienteId).FirstOrDefault(c => c.IdCuenta == id)
                    ?? throw new ExcepcionNegocio(TipoError.NoEncontrado, CuentaMashupServicio.CuentaInexistente);
                return MapeadorMashup.AConversion(conversiones.Convertir(propia.Saldo, propia.Moneda, moneda));
            }
            return MapeadorMashup.AConversion(
                conversiones.Convertir(CuentaMashupServicio.LeerValor(importe), Moneda(origen), moneda));
        });

    public Resultado<List<AgenciaContrato>> Agencias(Acceso acceso) =>
        Operar(() =>
        {
            Autenticar(acceso);
            return agencias.Disponibles().Select(MapeadorMashup.AAgencia).ToList();
        });

    public Resultado<List<ComercioContrato>> Comercios(Acceso acceso) =>
        Operar(() =>
        {
            Administrador(acceso);
            return ListarComercios();
        });

    public Resultado<List<ComercioContrato>> RegistrarComercio(Acceso acceso, SolicitudComercio solicitud) =>
        Operar(() =>
        {
            Administrador(acceso);
            establecimientos.Registrar(solicitud);
            return ListarComercios();
        });

    public Resultado<QrContrato> GenerarQR(Acceso acceso, string? idComercio) =>
        Operar(() =>
        {
            Administrador(acceso);
            return Qr(codigosQR.Generar(Id(idComercio)));
        });

    public Resultado<QrContrato> ObtenerQR(Acceso acceso, string? idQR) =>
        Operar(() =>
        {
            Administrador(acceso);
            return Qr(Id(idQR));
        });

    public Resultado<DatosComercioContrato> IdentificarComercio(Acceso acceso, string? token) =>
        Operar(() =>
        {
            Cliente(acceso);
            return MapeadorMashup.ADatosComercio(pagos.Identificar(PagoServicio.LeerToken(token)));
        });

    public Resultado<ReferenciaContrato> Pagar(Acceso acceso, string? idCuenta, string? token, string? importe,
        string? clave) =>
        Operar(() =>
        {
            var usuario = Cliente(acceso);
            if (string.IsNullOrWhiteSpace(clave) || clave.Length > PagoServicio.LongitudClave)
            {
                throw new ExcepcionNegocio(TipoError.Validacion, "La solicitud de pago no es válida");
            }
            return new ReferenciaContrato(pagos.Pagar(usuario.ClienteId, Id(idCuenta),
                PagoServicio.LeerToken(token), CuentaMashupServicio.LeerValor(importe), clave));
        });

    public Resultado<PagoContrato> Comprobante(Acceso acceso, string? referencia) =>
        Operar(() => MapeadorMashup.APago(pagos.Comprobante(Cliente(acceso).ClienteId, referencia)));

    public Resultado<List<PagoContrato>> HistorialPagos(Acceso acceso) =>
        Operar(() => pagos.Historial(Cliente(acceso).ClienteId).Select(MapeadorMashup.APago).ToList());

    private List<ComercioContrato> ListarComercios() =>
        establecimientos.Listar().Select(MapeadorMashup.AComercio).ToList();

    private QrContrato Qr(long? idQR)
    {
        string contenido = codigosQR.Contenido(idQR)
            ?? throw new ExcepcionNegocio(TipoError.NoEncontrado, "El código QR no está disponible");
        return new QrContrato(idQR!.Value.ToString(CultureInfo.InvariantCulture), contenido,
            Convert.ToBase64String(generadorQR.GenerarPng(contenido)));
    }

    private UsuarioSesion Administrador(Acceso acceso)
    {
        var usuario = Autenticar(acceso);
        return usuario.Rol == UsuarioSesion.RolAdmin
            ? usuario
            : throw new ExcepcionMonster(CodigoError.PERM_001);
    }

    private static string? Moneda(string? texto) => texto?.Trim().ToUpperInvariant();

    private Resultado<T> Operar<T>(Func<T> operacion) =>
        Ejecutar(() =>
        {
            try
            {
                return operacion();
            }
            catch (ExcepcionNegocio e)
            {
                throw Traducir(e);
            }
        });

    public static ExcepcionMonster Traducir(ExcepcionNegocio e)
    {
        CodigoError codigo = e.Tipo switch
        {
            TipoError.Validacion => CodigoError.DATA_001,
            TipoError.Autenticacion => CodigoError.AUTH_001,
            TipoError.Bloqueo => CodigoError.AUTH_002,
            TipoError.NoEncontrado => CodigoError.MSH_001,
            TipoError.Conflicto => CodigoError.MSH_003,
            TipoError.ServicioExterno => CodigoError.MSH_004,
            _ => CodigoError.MSH_002
        };
        return new ExcepcionMonster(codigo, e.Message);
    }

    private UsuarioSesion Autenticar(Acceso acceso) =>
        autenticacion.Autenticar(acceso.Usuario, acceso.Clave, acceso.Origen);

    private UsuarioSesion Cliente(Acceso acceso)
    {
        var usuario = Autenticar(acceso);
        return usuario.Rol == UsuarioSesion.RolCliente
            ? usuario
            : throw new ExcepcionMonster(CodigoError.PERM_001);
    }

    private static long? Id(string? texto) =>
        long.TryParse(texto?.Trim(), NumberStyles.Integer, CultureInfo.InvariantCulture, out long id) ? id : null;
}
