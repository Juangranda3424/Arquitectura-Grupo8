using System.Data.Common;
using ec.edu.monster.db;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.modelo;

namespace ec.edu.monster.servicios;

/// <summary>
/// Operaciones que cambian el saldo de las cuentas: depósito, retiro y transferencia.
/// Cada operación es una transacción: o se guardan todos sus cambios o ninguno.
/// Las operaciones públicas son <c>virtual</c> para poder sustituirlas con Moq en las pruebas.
/// </summary>
public class CuentaServicio
{
    private readonly AccesoDB _accesoDB;
    private readonly AutenticacionServicio _autenticacionServicio;
    private readonly ICuentaRepositorio _cuentaRepositorio;
    private readonly IMovimientoRepositorio _movimientoRepositorio;

    public CuentaServicio(AccesoDB accesoDB, AutenticacionServicio autenticacionServicio,
        ICuentaRepositorio cuentaRepositorio, IMovimientoRepositorio movimientoRepositorio)
    {
        _accesoDB = accesoDB;
        _autenticacionServicio = autenticacionServicio;
        _cuentaRepositorio = cuentaRepositorio;
        _movimientoRepositorio = movimientoRepositorio;
    }

    // ------------------------------------------------------------------ operaciones

    public virtual OperacionCuentaRespuesta Depositar(string codigoCuenta, decimal importe,
        string usuarioEmpleado, string claveEmpleado) =>
        Transaccional.Ejecutar(_accesoDB, transaccion =>
        {
            Empleado empleado = _autenticacionServicio.Autenticar(transaccion, usuarioEmpleado, claveEmpleado);
            Cuenta cuenta = CuentaParaActualizar(transaccion, codigoCuenta, CodigoError.CTA_001);
            ValidarActiva(cuenta, null);

            decimal saldoNuevo = CalcularSaldoTrasDeposito(cuenta.Saldo, importe);
            int numero = RegistrarMovimiento(transaccion, cuenta, empleado, Movimiento.TipoDeposito,
                importe, null, saldoNuevo);

            return new OperacionCuentaRespuesta(cuenta.Codigo, importe, cuenta.Saldo, saldoNuevo, numero);
        });

    public virtual OperacionCuentaRespuesta Retirar(string codigoCuenta, decimal importe,
        string usuarioEmpleado, string claveEmpleado) =>
        Transaccional.Ejecutar(_accesoDB, transaccion =>
        {
            Empleado empleado = _autenticacionServicio.Autenticar(transaccion, usuarioEmpleado, claveEmpleado);
            Cuenta cuenta = CuentaParaActualizar(transaccion, codigoCuenta, CodigoError.CTA_001);
            ValidarActiva(cuenta, null);
            ExigirSaldoSuficiente(cuenta, importe);

            decimal saldoNuevo = CalcularSaldoTrasRetiro(cuenta.Saldo, importe);
            int numero = RegistrarMovimiento(transaccion, cuenta, empleado, Movimiento.TipoRetiro,
                importe, null, saldoNuevo);

            return new OperacionCuentaRespuesta(cuenta.Codigo, importe, cuenta.Saldo, saldoNuevo, numero);
        });

    public virtual TransferenciaRespuesta Transferir(string cuentaOrigen, string cuentaDestino,
        decimal importe, string usuarioEmpleado, string claveEmpleado) =>
        Transaccional.Ejecutar(_accesoDB, transaccion =>
        {
            Empleado empleado = _autenticacionServicio.Autenticar(transaccion, usuarioEmpleado, claveEmpleado);
            if (cuentaOrigen == cuentaDestino)
            {
                throw new ExcepcionMonster(CodigoError.CTA_005);
            }

            // Se bloquean las dos filas siempre en el mismo orden (código ascendente)
            // para que dos transferencias cruzadas no se bloqueen entre sí.
            Cuenta origen;
            Cuenta destino;
            if (string.CompareOrdinal(cuentaOrigen, cuentaDestino) < 0)
            {
                origen = CuentaParaActualizar(transaccion, cuentaOrigen, CodigoError.CTA_001);
                destino = CuentaParaActualizar(transaccion, cuentaDestino, CodigoError.CTA_007);
            }
            else
            {
                destino = CuentaParaActualizar(transaccion, cuentaDestino, CodigoError.CTA_007);
                origen = CuentaParaActualizar(transaccion, cuentaOrigen, CodigoError.CTA_001);
            }

            ValidarActiva(origen, null);
            ValidarActiva(destino, "La cuenta destino no está activa");
            if (origen.CodigoMoneda != destino.CodigoMoneda)
            {
                throw new ExcepcionMonster(CodigoError.CTA_006);
            }
            ExigirSaldoSuficiente(origen, importe);

            decimal saldoNuevoOrigen = CalcularSaldoTrasRetiro(origen.Saldo, importe);
            decimal saldoNuevoDestino = CalcularSaldoTrasDeposito(destino.Saldo, importe);
            int numeroOrigen = RegistrarMovimiento(transaccion, origen, empleado,
                Movimiento.TipoTransferenciaSalida, importe, destino.Codigo, saldoNuevoOrigen);
            int numeroDestino = RegistrarMovimiento(transaccion, destino, empleado,
                Movimiento.TipoTransferenciaIngreso, importe, origen.Codigo, saldoNuevoDestino);

            return new TransferenciaRespuesta(origen.Codigo, destino.Codigo, importe,
                origen.Saldo, saldoNuevoOrigen, destino.Saldo, saldoNuevoDestino,
                numeroOrigen, numeroDestino);
        });

    // ------------------------------------------------------------------ cálculos (sin acceso a datos)

    public static decimal CalcularSaldoTrasDeposito(decimal saldo, decimal importe) => saldo + importe;

    public static decimal CalcularSaldoTrasRetiro(decimal saldo, decimal importe) => saldo - importe;

    public static bool HaySaldoSuficiente(decimal saldo, decimal importe) => saldo >= importe;

    // ------------------------------------------------------------------ reglas

    private Cuenta CuentaParaActualizar(DbTransaction transaccion, string codigo, CodigoError noExiste) =>
        _cuentaRepositorio.BuscarPorCodigoParaActualizar(transaccion, codigo)
            ?? throw new ExcepcionMonster(noExiste);

    private static void ValidarActiva(Cuenta cuenta, string? mensaje)
    {
        if (!cuenta.EstaActiva())
        {
            throw mensaje is null
                ? new ExcepcionMonster(CodigoError.CTA_002)
                : new ExcepcionMonster(CodigoError.CTA_002, mensaje);
        }
    }

    private static void ExigirSaldoSuficiente(Cuenta cuenta, decimal importe)
    {
        if (!HaySaldoSuficiente(cuenta.Saldo, importe))
        {
            throw new ExcepcionMonster(CodigoError.CTA_004);
        }
    }

    // ------------------------------------------------------------------ persistencia

    /// <summary>
    /// Registra un movimiento y actualiza el saldo y el contador de la cuenta.
    /// </summary>
    /// <returns>Número del movimiento registrado.</returns>
    private int RegistrarMovimiento(DbTransaction transaccion, Cuenta cuenta, Empleado empleado,
        string tipo, decimal importe, string? cuentaReferencia, decimal saldoNuevo)
    {
        int numero = _movimientoRepositorio.ObtenerUltimoNumero(transaccion, cuenta.Codigo) + 1;
        _movimientoRepositorio.Insertar(transaccion, new Movimiento(cuenta.Codigo, numero,
            DateOnly.FromDateTime(DateTime.Now), empleado.Codigo, tipo, importe, cuentaReferencia));
        _cuentaRepositorio.ActualizarSaldo(transaccion, cuenta.Codigo, saldoNuevo,
            cuenta.ContadorMovimientos + 1);
        return numero;
    }
}
