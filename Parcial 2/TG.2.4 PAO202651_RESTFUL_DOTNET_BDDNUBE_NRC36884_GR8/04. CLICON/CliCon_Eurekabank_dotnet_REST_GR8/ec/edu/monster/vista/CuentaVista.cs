namespace ec.edu.monster.vista;

/// <summary>
/// Formularios y resultados de depósito, retiro y transferencia. Solo captura y dibuja: no valida ni decide.
/// Recibe y devuelve texto; los resultados llegan ya formateados por el controlador.
/// </summary>
public class CuentaVista : VistaBase
{
    public virtual string PedirCodigoCuenta() => Pedir(Textos.CodigoCuenta);

    public virtual string PedirCuentaOrigen() => Pedir(Textos.CuentaOrigen);

    public virtual string PedirCuentaDestino() => Pedir(Textos.CuentaDestino);

    public virtual string PedirImporte() => Pedir(Textos.Importe);

    /// <summary>Mensaje de éxito seguido de las líneas del resultado (cada una puede traer su propia sangría).</summary>
    public virtual void MostrarResultado(string mensaje, IReadOnlyList<string> lineas)
    {
        Mostrar("");
        Mostrar(mensaje);
        foreach (string linea in lineas)
        {
            Mostrar("  " + linea);
        }
        Mostrar("");
    }
}
