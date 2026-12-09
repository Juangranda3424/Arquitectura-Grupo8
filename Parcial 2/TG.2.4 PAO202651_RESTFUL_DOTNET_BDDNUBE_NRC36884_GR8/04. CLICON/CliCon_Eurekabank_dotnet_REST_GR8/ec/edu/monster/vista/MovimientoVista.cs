namespace ec.edu.monster.vista;

/// <summary>
/// Consulta de movimientos: pide la cuenta y dibuja la lista como una tabla alineada con encabezado, columnas
/// ajustadas al contenido y la acción destacada como etiqueta verde (ingreso) o roja (salida). Recibe filas de texto
/// ya formateadas por el controlador (identidad compartida S8).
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
        Consola.Titulo(encabezado);
        Consola.Linea(cantidad);
        var celdas = new List<Consola.Celda[]>();
        foreach (string[] fila in filas)
        {
            var celdasFila = new Consola.Celda[columnas.Length];
            for (int c = 0; c < columnas.Length; c++)
            {
                celdasFila[c] = Celda(c < fila.Length ? fila[c] : "", columnas[c]);
            }
            celdas.Add(celdasFila);
        }
        Consola.Tabla(columnas, celdas, columnaDerecha);
    }

    /// <summary>La acción se muestra como etiqueta verde o roja y el importe destacado; el resto, con el color de contenido.</summary>
    private static Consola.Celda Celda(string? valor, string columna)
    {
        string texto = valor ?? "";
        if (Textos.Accion.Equals(columna))
        {
            if (string.Equals(Textos.AccionIngreso, texto, StringComparison.OrdinalIgnoreCase))
            {
                return Consola.Celda.Con(" " + texto + " ", Consola.Codigo(Tema.Rol.Exito));
            }
            if (string.Equals(Textos.AccionSalida, texto, StringComparison.OrdinalIgnoreCase))
            {
                return Consola.Celda.Con(" " + texto + " ", Consola.Codigo(Tema.Rol.Error));
            }
        }
        if (Textos.Importe.Equals(columna))
        {
            return Consola.Celda.Con(texto, Consola.CodigoNegrita(Tema.Rol.Texto));
        }
        return Consola.Celda.De(texto);
    }
}
