namespace ec.edu.monster.vista;

/// <summary>
/// Un movimiento de la tabla, con los textos del servidor (<paramref name="CuentaReferencia"/> es nula si no aplica);
/// las propiedades <c>…Texto</c> son las que se dibujan, ya con el formato de presentación.
/// </summary>
public sealed record FilaMovimiento(string? Numero, string? Fecha, string? Tipo, string? Accion, string? Importe,
    string? Empleado, string? CuentaReferencia)
{
    public string NumeroTexto => Numero ?? "";
    public string FechaTexto => Formato.Fecha(Fecha);
    public string TipoTexto => Tipo ?? "";
    public string AccionTexto => Formato.Accion(Accion);
    public string ImporteTexto => Formato.Moneda(Importe);
    public string EmpleadoTexto => Empleado ?? "";
    public string CuentaReferenciaTexto => CuentaReferencia ?? "";
}
