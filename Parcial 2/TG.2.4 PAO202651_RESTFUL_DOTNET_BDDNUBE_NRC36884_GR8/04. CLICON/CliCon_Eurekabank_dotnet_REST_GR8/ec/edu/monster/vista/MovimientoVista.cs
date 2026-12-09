using System.Text;

namespace ec.edu.monster.vista;

/// <summary>
/// Consulta de movimientos: pide la cuenta y dibuja la lista como una tabla de texto cuyas columnas se ajustan al
/// contenido. Recibe filas de texto ya formateadas por el controlador.
/// </summary>
public class MovimientoVista : VistaBase
{
    public virtual string PedirCodigoCuenta() => Pedir(Textos.CodigoCuenta);

    /// <param name="encabezado">Texto sobre la tabla.</param>
    /// <param name="cantidad">Texto con la cantidad de movimientos.</param>
    /// <param name="columnas">Títulos de las columnas.</param>
    /// <param name="filas">Una fila por movimiento, en el orden en que debe mostrarse.</param>
    /// <param name="columnaDerecha">Índice de la columna que se alinea a la derecha (los importes), o -1.</param>
    public virtual void MostrarMovimientos(string encabezado, string cantidad, string[] columnas,
        IReadOnlyList<string[]> filas, int columnaDerecha)
    {
        var anchos = new int[columnas.Length];
        for (int c = 0; c < columnas.Length; c++)
        {
            anchos[c] = columnas[c].Length;
            foreach (string[] fila in filas)
            {
                anchos[c] = Math.Max(anchos[c], (fila[c] ?? "").Length);
            }
        }

        string titulos = Formatear(columnas, anchos, columnaDerecha);
        Mostrar("");
        Mostrar(encabezado);
        Mostrar(cantidad);
        Mostrar("");
        Mostrar(titulos);
        Mostrar(new string('-', titulos.Length));
        foreach (string[] fila in filas)
        {
            Mostrar(Formatear(fila, anchos, columnaDerecha));
        }
        Mostrar("");
    }

    private static string Formatear(string[] celdas, int[] anchos, int columnaDerecha)
    {
        var linea = new StringBuilder();
        for (int c = 0; c < celdas.Length; c++)
        {
            string celda = celdas[c] ?? "";
            linea.Append(c == columnaDerecha ? celda.PadLeft(anchos[c]) : celda.PadRight(anchos[c]));
            if (c < celdas.Length - 1)
            {
                linea.Append("  ");
            }
        }
        return linea.ToString().TrimEnd();
    }
}
