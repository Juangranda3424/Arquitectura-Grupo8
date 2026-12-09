using ec.edu.monster.servicios;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Los cálculos son funciones puras: se prueban sin base de datos y sin dobles.
/// </summary>
public class CuentaServicioCalculosPruebas
{
    [Fact]
    public void ElDepositoSumaExactamenteElImporte()
    {
        decimal saldo = CuentaServicio.CalcularSaldoTrasDeposito(6900.00m, 100m);

        Assert.Equal("7000.00", saldo.ToString("F2", System.Globalization.CultureInfo.InvariantCulture));
        Assert.Equal(7000.00m, saldo);
    }

    [Fact]
    public void ElRetiroRestaExactamenteElImporte()
    {
        decimal saldo = CuentaServicio.CalcularSaldoTrasRetiro(7000.00m, 50.25m);

        Assert.Equal(6949.75m, saldo);
    }

    [Fact]
    public void LosDecimalesSonExactosYNoAcumulanErrorDePuntoFlotante()
    {
        decimal saldo = CuentaServicio.CalcularSaldoTrasDeposito(0.10m, 0.20m);

        Assert.Equal(0.30m, saldo);
    }

    [Fact]
    public void ElSaldoIgualAlImporteEsSuficiente()
    {
        Assert.True(CuentaServicio.HaySaldoSuficiente(100.00m, 100m));
    }

    [Fact]
    public void ElSaldoMayorAlImporteEsSuficiente()
    {
        Assert.True(CuentaServicio.HaySaldoSuficiente(100.01m, 100m));
    }

    [Fact]
    public void ElSaldoMenorAlImporteNoEsSuficiente()
    {
        Assert.False(CuentaServicio.HaySaldoSuficiente(99.99m, 100m));
    }
}
