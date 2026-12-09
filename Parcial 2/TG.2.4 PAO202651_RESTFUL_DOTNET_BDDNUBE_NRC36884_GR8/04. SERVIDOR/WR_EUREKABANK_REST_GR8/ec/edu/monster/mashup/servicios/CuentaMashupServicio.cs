using System.Globalization;
using System.Text.RegularExpressions;
using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

public partial class CuentaMashupServicio(ICuentaMashupRepositorio cuentas, IMovimientoMashupRepositorio movimientos,
    ITransaccionalMashup transaccional, TimeProvider reloj)
{
    public const string CuentaInexistente = "La cuenta no existe";
    public const string CuentaInactiva = "La cuenta no está activa";
    public const string SaldoInsuficiente = "Saldo insuficiente";
    public const string ValorNoPositivo = "El valor debe ser mayor que cero";
    public const string ValorInvalido = "Ingrese un valor numérico con máximo 2 decimales, usando punto decimal";
    public const string SaldoExcedido = "La operación supera el saldo máximo permitido";
    private const decimal Maximo = 9999999999999.99m;

    [GeneratedRegex(@"^-?[0-9]{1,13}(\.[0-9]{1,2})?\z")]
    private static partial Regex Numero();

    public IReadOnlyList<Cuenta> Listar(long idCliente) => cuentas.ListarPorCliente(idCliente);

    public IReadOnlyList<Movimiento> Historial(long idCliente, long? idCuenta)
    {
        if (!Listar(idCliente).Any(c => c.IdCuenta == idCuenta))
        {
            throw Inexistente();
        }
        return movimientos.ListarPorCuenta(idCuenta!.Value);
    }

    public ResultadoOperacion Depositar(long idCliente, long? idCuenta, decimal valor) =>
        Operar(idCliente, idCuenta, valor, TipoMovimiento.Deposito, "Depósito bancario");

    public ResultadoOperacion Retirar(long idCliente, long? idCuenta, decimal valor) =>
        Operar(idCliente, idCuenta, valor, TipoMovimiento.Retiro, "Retiro bancario");

    public static decimal LeerValor(string? texto)
    {
        string limpio = texto?.Trim() ?? "";
        if (!Numero().IsMatch(limpio))
        {
            throw new ExcepcionNegocio(TipoError.Validacion, ValorInvalido);
        }
        return decimal.Parse(limpio, NumberStyles.Number, CultureInfo.InvariantCulture);
    }

    public static void ValidarValor(decimal valor)
    {
        if (valor <= 0)
        {
            throw new ExcepcionNegocio(TipoError.Validacion, ValorNoPositivo);
        }
        if (decimal.Round(valor, 2) != valor || valor > Maximo)
        {
            throw new ExcepcionNegocio(TipoError.Validacion, ValorInvalido);
        }
    }

    public static decimal CalcularSaldo(decimal saldo, decimal valor, string tipo)
    {
        decimal nuevo = TipoMovimiento.EsSalida(tipo) ? saldo - valor : saldo + valor;
        if (nuevo < 0)
        {
            throw new ExcepcionNegocio(SaldoInsuficiente);
        }
        if (nuevo > Maximo)
        {
            throw new ExcepcionNegocio(SaldoExcedido);
        }
        return nuevo;
    }

    private ResultadoOperacion Operar(long idCliente, long? idCuenta, decimal valor, string tipo,
        string descripcion)
    {
        ValidarValor(valor);
        if (idCuenta is not long id)
        {
            throw Inexistente();
        }
        return transaccional.Ejecutar(contexto =>
        {
            // La cuenta ajena se responde igual que la inexistente, para no revelarla.
            Cuenta? cuenta = cuentas.BuscarParaActualizar(contexto, id);
            if (cuenta is null || cuenta.IdCliente != idCliente)
            {
                throw Inexistente();
            }
            if (cuenta.Estado != Cuenta.Activa)
            {
                throw new ExcepcionNegocio(CuentaInactiva);
            }
            decimal anterior = cuenta.Saldo;
            cuenta.Saldo = CalcularSaldo(anterior, valor, tipo);
            movimientos.Guardar(contexto, new Movimiento
            {
                IdCuenta = id,
                Tipo = tipo,
                Valor = valor,
                // Hora del servidor de aplicaciones: la de la base puede estar en otra zona.
                Fecha = reloj.GetLocalNow().DateTime,
                Descripcion = descripcion,
                SaldoResultante = cuenta.Saldo
            });
            return new ResultadoOperacion(tipo, valor, anterior, cuenta.Saldo, cuenta.NumeroCuenta, cuenta.Moneda);
        });
    }

    private static ExcepcionNegocio Inexistente() => new(TipoError.NoEncontrado, CuentaInexistente);
}
