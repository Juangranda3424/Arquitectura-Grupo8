namespace ec.edu.monster.vista;

/// <summary>
/// Lo que muestra la tarjeta de resultado de una operación que cambia un saldo, tal como lo entrega el servidor (la
/// presentación aplica el formato). <paramref name="Suma"/> es verdadero si el saldo sube (depósito, destino de una
/// transferencia).
/// </summary>
public sealed record DatosMovimiento(string Estado, bool Suma, string? Importe, string? SaldoAnterior,
    string? SaldoNuevo, string? Cuenta, string? NumeroMovimiento)
{
    /// <summary>Monto con signo y símbolo, p. ej. <c>+$250.00</c>.</summary>
    public string Monto => Formato.MonedaConSigno(Importe, Suma);

    /// <summary>Variación <c>{antes} → {después}</c>.</summary>
    public string Variacion => Formato.Moneda(SaldoAnterior) + " → " + Formato.Moneda(SaldoNuevo);

    public string Pie => Textos.PieMovimiento(Cuenta, NumeroMovimiento);
}
