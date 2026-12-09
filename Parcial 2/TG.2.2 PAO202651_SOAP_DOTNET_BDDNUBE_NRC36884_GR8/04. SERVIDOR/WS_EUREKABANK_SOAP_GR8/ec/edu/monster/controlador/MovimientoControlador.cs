using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;

namespace ec.edu.monster.controlador;

/// <summary>
/// Valida la forma de las entradas de la consulta de movimientos y delega en el servicio.
/// </summary>
public class MovimientoControlador : ControladorBase
{
    private readonly MovimientoServicio _movimientoServicio;

    public MovimientoControlador(MovimientoServicio movimientoServicio)
    {
        _movimientoServicio = movimientoServicio;
    }

    public Resultado<List<MovimientoDetalleRespuesta>> ObtenerMovimientos(string? codigoCuenta,
        string? usuarioEmpleado, string? claveEmpleado) =>
        Ejecutar(() =>
        {
            string cuenta = ValidadorForma.DigitosExactos(codigoCuenta, "código de cuenta", Cuenta.LongitudCodigo);
            string usuario = ValidadorForma.TextoHasta(usuarioEmpleado, "usuario del empleado", Empleado.LongitudMaximaUsuario);
            string clave = ValidadorForma.TextoHasta(claveEmpleado, "clave del empleado", Empleado.LongitudMaximaClave);
            return _movimientoServicio.ObtenerMovimientos(cuenta, usuario, clave);
        });
}
