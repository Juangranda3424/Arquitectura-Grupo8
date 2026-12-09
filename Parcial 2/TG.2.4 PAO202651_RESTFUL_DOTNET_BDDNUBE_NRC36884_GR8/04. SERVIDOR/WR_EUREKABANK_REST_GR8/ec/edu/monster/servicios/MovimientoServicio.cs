using ec.edu.monster.db;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;

namespace ec.edu.monster.servicios;

/// <summary>
/// Consulta de movimientos de una cuenta.
/// </summary>
public class MovimientoServicio
{
    private readonly AccesoDB _accesoDB;
    private readonly AutenticacionServicio _autenticacionServicio;
    private readonly ICuentaRepositorio _cuentaRepositorio;
    private readonly IMovimientoRepositorio _movimientoRepositorio;

    public MovimientoServicio(AccesoDB accesoDB, AutenticacionServicio autenticacionServicio,
        ICuentaRepositorio cuentaRepositorio, IMovimientoRepositorio movimientoRepositorio)
    {
        _accesoDB = accesoDB;
        _autenticacionServicio = autenticacionServicio;
        _cuentaRepositorio = cuentaRepositorio;
        _movimientoRepositorio = movimientoRepositorio;
    }

    /// <summary>
    /// Movimientos de la cuenta, del más reciente al más antiguo.
    /// </summary>
    /// <exception cref="ExcepcionMonster">AUTH-001 si las credenciales no son válidas; CTA-001 si la cuenta no existe.</exception>
    public virtual List<MovimientoDetalleRespuesta> ObtenerMovimientos(string codigoCuenta,
        string usuarioEmpleado, string claveEmpleado) =>
        Transaccional.Ejecutar(_accesoDB, transaccion =>
        {
            _autenticacionServicio.Autenticar(transaccion, usuarioEmpleado, claveEmpleado);
            _ = _cuentaRepositorio.BuscarPorCodigo(transaccion, codigoCuenta)
                ?? throw new ExcepcionMonster(CodigoError.CTA_001);
            return _movimientoRepositorio.ListarDetallePorCuenta(transaccion, codigoCuenta);
        });
}
