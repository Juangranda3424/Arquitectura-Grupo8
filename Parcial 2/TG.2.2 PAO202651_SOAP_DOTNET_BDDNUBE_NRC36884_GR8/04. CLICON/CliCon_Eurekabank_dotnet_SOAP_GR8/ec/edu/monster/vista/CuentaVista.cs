namespace ec.edu.monster.vista;

/// <summary>
/// Formularios y resultados de depósito, retiro y transferencia. Solo captura y dibuja: no valida ni decide.
/// Recibe y devuelve texto; los resultados llegan ya formateados por el controlador y, con la interfaz en color, se
/// muestran como una ficha de recuadro verde con las etiquetas alineadas (identidad compartida S8).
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
        if (Consola.Color)
        {
            Consola.Ficha(Consola.Simbolo("✔", "[OK]") + " " + mensaje, lineas);
            return;
        }
        Mostrar("");
        Mostrar(mensaje);
        foreach (string linea in lineas)
        {
            Mostrar("  " + linea);
        }
        Mostrar("");
    }
}
