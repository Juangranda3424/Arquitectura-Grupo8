using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;

namespace ec.edu.monster.controlador;

/// <summary>
/// Valida la forma de las entradas de depósito, retiro y transferencia y delega en el servicio.
/// Las entradas llegan como texto; aquí se validan y se convierten a sus tipos reales.
/// </summary>
public class CuentaControlador : ControladorBase
{
    private const int MaxEnterosImporte = 10;
    private const int MaxDecimalesImporte = 2;

    private readonly CuentaServicio _cuentaServicio;

    public CuentaControlador(CuentaServicio cuentaServicio)
    {
        _cuentaServicio = cuentaServicio;
    }

    public Resultado<OperacionCuentaRespuesta> Depositar(string? codigoCuenta, string? importe,
        string? usuarioEmpleado, string? claveEmpleado) =>
        Ejecutar(() =>
        {
            string cuenta = CodigoCuenta(codigoCuenta, "código de cuenta");
            decimal monto = Importe(importe);
            string usuario = UsuarioEmpleado(usuarioEmpleado);
            string clave = ClaveEmpleado(claveEmpleado);
            return _cuentaServicio.Depositar(cuenta, monto, usuario, clave);
        });

    public Resultado<OperacionCuentaRespuesta> Retirar(string? codigoCuenta, string? importe,
        string? usuarioEmpleado, string? claveEmpleado) =>
        Ejecutar(() =>
        {
            string cuenta = CodigoCuenta(codigoCuenta, "código de cuenta");
            decimal monto = Importe(importe);
            string usuario = UsuarioEmpleado(usuarioEmpleado);
            string clave = ClaveEmpleado(claveEmpleado);
            return _cuentaServicio.Retirar(cuenta, monto, usuario, clave);
        });

    public Resultado<TransferenciaRespuesta> Transferir(string? cuentaOrigen, string? cuentaDestino,
        string? importe, string? usuarioEmpleado, string? claveEmpleado) =>
        Ejecutar(() =>
        {
            string origen = CodigoCuenta(cuentaOrigen, "cuenta de origen");
            string destino = CodigoCuenta(cuentaDestino, "cuenta de destino");
            decimal monto = Importe(importe);
            string usuario = UsuarioEmpleado(usuarioEmpleado);
            string clave = ClaveEmpleado(claveEmpleado);
            return _cuentaServicio.Transferir(origen, destino, monto, usuario, clave);
        });

    private static string CodigoCuenta(string? valor, string campo) =>
        ValidadorForma.DigitosExactos(valor, campo, Cuenta.LongitudCodigo);

    private static decimal Importe(string? valor) =>
        ValidadorForma.DecimalPositivo(valor, "importe", MaxEnterosImporte, MaxDecimalesImporte);

    private static string UsuarioEmpleado(string? valor) =>
        ValidadorForma.TextoHasta(valor, "usuario del empleado", Empleado.LongitudMaximaUsuario);

    private static string ClaveEmpleado(string? valor) =>
        ValidadorForma.TextoHasta(valor, "clave del empleado", Empleado.LongitudMaximaClave);
}
