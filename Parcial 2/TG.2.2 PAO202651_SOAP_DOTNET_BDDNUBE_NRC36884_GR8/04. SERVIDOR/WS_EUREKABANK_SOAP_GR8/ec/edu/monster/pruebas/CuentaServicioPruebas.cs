using System.Data.Common;
using ec.edu.monster.db;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Orquestación del servicio con la base de datos simulada: se comprueba qué se pide a los
/// repositorios, en qué orden y cómo termina la transacción.
/// </summary>
public class CuentaServicioPruebas
{
    private static readonly Empleado Empleado = new("0001", "Romero", "Castillo",
        "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    private readonly Mock<AccesoDB> _accesoDB = new();
    private readonly Mock<AutenticacionServicio> _autenticacionServicio = new(null!, null!);
    private readonly Mock<ICuentaRepositorio> _cuentaRepositorio = new();
    private readonly Mock<IMovimientoRepositorio> _movimientoRepositorio = new();
    private readonly List<string> _bloqueos = [];
    private ConexionFalsa _conexion = new();

    private CuentaServicio Servicio => new(_accesoDB.Object, _autenticacionServicio.Object,
        _cuentaRepositorio.Object, _movimientoRepositorio.Object);

    private DbTransaction Tx => _conexion.Transaccion;

    public CuentaServicioPruebas()
    {
        UsarConexion(new ConexionFalsa());
    }

    private void UsarConexion(ConexionFalsa conexion)
    {
        _conexion = conexion;
        _accesoDB.Setup(a => a.ObtenerConexion()).Returns(conexion);
        _autenticacionServicio.Setup(a => a.Autenticar(Tx, "cromero", "chicho")).Returns(Empleado);
    }

    private static Cuenta Cuenta(string codigo, string moneda, string saldo, string estado, int contador) =>
        new(codigo, moneda, decimal.Parse(saldo, System.Globalization.CultureInfo.InvariantCulture), estado, contador);

    private void Existe(Cuenta cuenta, int ultimoNumero)
    {
        _cuentaRepositorio.Setup(c => c.BuscarPorCodigoParaActualizar(Tx, cuenta.Codigo))
            .Callback<DbTransaction, string>((_, codigo) => _bloqueos.Add(codigo))
            .Returns(cuenta);
        _movimientoRepositorio.Setup(m => m.ObtenerUltimoNumero(Tx, cuenta.Codigo)).Returns(ultimoNumero);
    }

    private List<Movimiento> CapturarMovimientos()
    {
        var movimientos = new List<Movimiento>();
        _movimientoRepositorio.Setup(m => m.Insertar(Tx, It.IsAny<Movimiento>()))
            .Callback<DbTransaction, Movimiento>((_, movimiento) => movimientos.Add(movimiento));
        return movimientos;
    }

    private void VerificarTransaccionConfirmada()
    {
        Assert.Equal(1, _conexion.Transaccion.Confirmaciones);
        Assert.Equal(0, _conexion.Transaccion.Reversiones);
        Assert.True(_conexion.Cerrada);
    }

    private void VerificarTransaccionRevertida()
    {
        Assert.Equal(1, _conexion.Transaccion.Reversiones);
        Assert.Equal(0, _conexion.Transaccion.Confirmaciones);
        Assert.True(_conexion.Cerrada);
        _movimientoRepositorio.Verify(m => m.Insertar(It.IsAny<DbTransaction>(), It.IsAny<Movimiento>()), Times.Never);
        _cuentaRepositorio.Verify(c => c.ActualizarSaldo(It.IsAny<DbTransaction>(), It.IsAny<string>(),
            It.IsAny<decimal>(), It.IsAny<int>()), Times.Never);
    }

    // ------------------------------------------------------------------ depósito

    [Fact]
    public void DepositarRegistraUnMovimientoActualizaElSaldoYConfirma()
    {
        Existe(Cuenta("00100001", "01", "6900.00", "ACTIVO", 7), 7);
        List<Movimiento> movimientos = CapturarMovimientos();

        OperacionCuentaRespuesta respuesta = Servicio.Depositar("00100001", 100m, "cromero", "chicho");

        Assert.Equal(6900.00m, respuesta.SaldoAnterior);
        Assert.Equal(7000.00m, respuesta.SaldoNuevo);
        Assert.Equal(8, respuesta.NumeroMovimiento);

        Movimiento movimiento = Assert.Single(movimientos);
        Assert.Equal("00100001", movimiento.CodigoCuenta);
        Assert.Equal(8, movimiento.Numero);
        Assert.Equal(Movimiento.TipoDeposito, movimiento.CodigoTipo);
        Assert.Equal("0001", movimiento.CodigoEmpleado);
        Assert.Equal(100m, movimiento.Importe);
        Assert.Null(movimiento.CuentaReferencia);
        Assert.Equal(DateOnly.FromDateTime(DateTime.Now), movimiento.Fecha);
        _cuentaRepositorio.Verify(c => c.ActualizarSaldo(Tx, "00100001", 7000.00m, 8), Times.Once);
        VerificarTransaccionConfirmada();
    }

    [Fact]
    public void DepositarEnUnaCuentaInexistenteLanzaCta001YRevierte()
    {
        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Depositar("99999999", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_001, e.Error);
        VerificarTransaccionRevertida();
    }

    [Fact]
    public void DepositarEnUnaCuentaInactivaLanzaCta002YRevierte()
    {
        Existe(Cuenta("00300001", "01", "0.00", "CANCELADO", 3), 3);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Depositar("00300001", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_002, e.Error);
        VerificarTransaccionRevertida();
    }

    [Fact]
    public void DepositarNoExigeLaClaveDeLaCuenta()
    {
        Existe(Cuenta("00100001", "01", "10.00", "ACTIVO", 1), 1);

        OperacionCuentaRespuesta respuesta = Servicio.Depositar("00100001", 5m, "cromero", "chicho");

        Assert.Equal(15.00m, respuesta.SaldoNuevo);
    }

    [Fact]
    public void ConCredencialesDeEmpleadoInvalidasNoSeTocaNingunaCuenta()
    {
        _autenticacionServicio.Setup(a => a.Autenticar(Tx, "cromero", "mal"))
            .Throws(new ExcepcionMonster(CodigoError.AUTH_001));

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Depositar("00100001", 100m, "cromero", "mal"));

        Assert.Equal(CodigoError.AUTH_001, e.Error);
        _cuentaRepositorio.VerifyNoOtherCalls();
        _movimientoRepositorio.VerifyNoOtherCalls();
        VerificarTransaccionRevertida();
    }

    // ------------------------------------------------------------------ retiro

    [Fact]
    public void RetirarRegistraUnMovimientoRestaElImporteYConfirma()
    {
        Existe(Cuenta("00100001", "01", "7000.00", "ACTIVO", 8), 8);
        List<Movimiento> movimientos = CapturarMovimientos();

        OperacionCuentaRespuesta respuesta = Servicio.Retirar("00100001", 50m, "cromero", "chicho");

        Assert.Equal(6950.00m, respuesta.SaldoNuevo);
        Assert.Equal(9, respuesta.NumeroMovimiento);
        Assert.Equal(Movimiento.TipoRetiro, Assert.Single(movimientos).CodigoTipo);
        _cuentaRepositorio.Verify(c => c.ActualizarSaldo(Tx, "00100001", 6950.00m, 9), Times.Once);
        VerificarTransaccionConfirmada();
    }

    [Fact]
    public void RetirarMasDelSaldoLanzaCta004YRevierte()
    {
        Existe(Cuenta("00100001", "01", "7000.00", "ACTIVO", 8), 8);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Retirar("00100001", 99999999m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_004, e.Error);
        VerificarTransaccionRevertida();
    }

    [Fact]
    public void RetirarTodoElSaldoEstaPermitidoYDejaLaCuentaEnCero()
    {
        Existe(Cuenta("00100001", "01", "100.00", "ACTIVO", 8), 8);

        OperacionCuentaRespuesta respuesta = Servicio.Retirar("00100001", 100m, "cromero", "chicho");

        Assert.Equal(0m, respuesta.SaldoNuevo);
        VerificarTransaccionConfirmada();
    }

    // ------------------------------------------------------------------ transferencia

    [Fact]
    public void TransferirRegistraSalidaEIngresoYActualizaAmbasCuentas()
    {
        Existe(Cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        Existe(Cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);
        List<Movimiento> movimientos = CapturarMovimientos();

        TransferenciaRespuesta respuesta = Servicio.Transferir("00200001", "00200002", 200m, "cromero", "chicho");

        Assert.Equal(6800.00m, respuesta.SaldoNuevoOrigen);
        Assert.Equal(7000.00m, respuesta.SaldoNuevoDestino);
        Assert.Equal(16, respuesta.NumeroMovimientoOrigen);
        Assert.Equal(4, respuesta.NumeroMovimientoDestino);

        Assert.Equal(2, movimientos.Count);
        Movimiento salida = movimientos[0];
        Movimiento ingreso = movimientos[1];
        Assert.Equal("00200001", salida.CodigoCuenta);
        Assert.Equal(Movimiento.TipoTransferenciaSalida, salida.CodigoTipo);
        Assert.Equal("00200002", salida.CuentaReferencia);
        Assert.Equal("00200002", ingreso.CodigoCuenta);
        Assert.Equal(Movimiento.TipoTransferenciaIngreso, ingreso.CodigoTipo);
        Assert.Equal("00200001", ingreso.CuentaReferencia);
        Assert.Equal("0001", salida.CodigoEmpleado);
        Assert.Equal("0001", ingreso.CodigoEmpleado);
        _cuentaRepositorio.Verify(c => c.ActualizarSaldo(Tx, "00200001", 6800.00m, 16), Times.Once);
        _cuentaRepositorio.Verify(c => c.ActualizarSaldo(Tx, "00200002", 7000.00m, 4), Times.Once);
        VerificarTransaccionConfirmada();
    }

    [Fact]
    public void TransferirBloqueaLasDosCuentasSiempreEnOrdenAscendenteDeCodigo()
    {
        Existe(Cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        Existe(Cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        // el origen tiene el código mayor: igual se bloquea primero el menor
        Servicio.Transferir("00200002", "00200001", 100m, "cromero", "chicho");

        Assert.Equal(["00200001", "00200002"], _bloqueos);
    }

    [Fact]
    public void TransferirALaMismaCuentaLanzaCta005SinBloquearNada()
    {
        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00200001", "00200001", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_005, e.Error);
        _cuentaRepositorio.VerifyNoOtherCalls();
        VerificarTransaccionRevertida();
    }

    [Fact]
    public void TransferirEntreMonedasDistintasLanzaCta006()
    {
        Existe(Cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        Existe(Cuenta("00200003", "02", "6000.00", "ACTIVO", 6), 6);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00200001", "00200003", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_006, e.Error);
        VerificarTransaccionRevertida();
    }

    [Fact]
    public void TransferirAUnaCuentaDestinoInexistenteLanzaCta007()
    {
        Existe(Cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00200001", "99999999", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_007, e.Error);
        VerificarTransaccionRevertida();
    }

    [Fact]
    public void TransferirDesdeUnaCuentaOrigenInexistenteLanzaCta001()
    {
        Existe(Cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00200001", "00200002", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_001, e.Error);
    }

    [Fact]
    public void SiAmbasCuentasNoExistenElErrorDependeDeCualCodigoEsMenor()
    {
        // origen menor: se lee primero y es el que falla
        ExcepcionMonster menorOrigen = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("11111111", "22222222", 100m, "cromero", "chicho"));
        // origen mayor: se lee primero el destino
        ExcepcionMonster mayorOrigen = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("22222222", "11111111", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_001, menorOrigen.Error);
        Assert.Equal(CodigoError.CTA_007, mayorOrigen.Error);
    }

    [Fact]
    public void TransferirAUnaCuentaDestinoInactivaLanzaCta002ConMensajeDeDestino()
    {
        Existe(Cuenta("00200001", "01", "7000.00", "ACTIVO", 15), 15);
        Existe(Cuenta("00300001", "01", "0.00", "CANCELADO", 3), 3);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00200001", "00300001", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_002, e.Error);
        Assert.Equal("La cuenta destino no está activa", e.Message);
    }

    [Fact]
    public void TransferirDesdeUnaCuentaOrigenInactivaLanzaCta002ConMensajeDelCatalogo()
    {
        Existe(Cuenta("00300001", "01", "0.00", "CANCELADO", 3), 3);
        Existe(Cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00300001", "00200002", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_002, e.Error);
        Assert.Equal(CodigoError.CTA_002.Mensaje, e.Message);
    }

    [Fact]
    public void TransferirMasDelSaldoDeOrigenLanzaCta004()
    {
        Existe(Cuenta("00200001", "01", "50.00", "ACTIVO", 15), 15);
        Existe(Cuenta("00200002", "01", "6800.00", "ACTIVO", 3), 3);

        ExcepcionMonster e = Assert.Throws<ExcepcionMonster>(
            () => Servicio.Transferir("00200001", "00200002", 100m, "cromero", "chicho"));

        Assert.Equal(CodigoError.CTA_004, e.Error);
        VerificarTransaccionRevertida();
    }

    // ------------------------------------------------------------------ fallos técnicos

    [Fact]
    public void UnFalloDeBaseDeDatosRevierteLaTransaccionYLaExcepcionContinua()
    {
        Existe(Cuenta("00100001", "01", "6900.00", "ACTIVO", 7), 7);
        var fallo = new InvalidOperationException("fallo simulado");
        _movimientoRepositorio.Setup(m => m.Insertar(Tx, It.IsAny<Movimiento>())).Throws(fallo);

        InvalidOperationException lanzada = Assert.Throws<InvalidOperationException>(
            () => Servicio.Depositar("00100001", 100m, "cromero", "chicho"));

        Assert.Same(fallo, lanzada);
        Assert.Equal(1, _conexion.Transaccion.Reversiones);
        Assert.Equal(0, _conexion.Transaccion.Confirmaciones);
        Assert.True(_conexion.Cerrada);
    }

    [Fact]
    public void SiElRollbackFallaSePropagaElErrorOriginalYSeCierraLaConexion()
    {
        UsarConexion(new ConexionFalsa(fallarAlRevertir: true));
        Existe(Cuenta("00100001", "01", "6900.00", "ACTIVO", 7), 7);
        var fallo = new InvalidOperationException("fallo simulado");
        _movimientoRepositorio.Setup(m => m.Insertar(Tx, It.IsAny<Movimiento>())).Throws(fallo);

        InvalidOperationException lanzada = Assert.Throws<InvalidOperationException>(
            () => Servicio.Depositar("00100001", 100m, "cromero", "chicho"));

        Assert.Same(fallo, lanzada);
        Assert.True(_conexion.Cerrada);
    }
}
