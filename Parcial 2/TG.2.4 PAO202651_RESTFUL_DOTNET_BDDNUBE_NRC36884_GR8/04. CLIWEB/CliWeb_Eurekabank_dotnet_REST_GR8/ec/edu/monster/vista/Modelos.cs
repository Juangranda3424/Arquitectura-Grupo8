namespace ec.edu.monster.vista;

// Lo que cada controlador entrega a su vista (el equivalente de los atributos de la petición del cliente Java). Solo texto
// ya listo para mostrar: la vista no conoce dto ni api. Los de las operaciones que cambian saldos viajan de un POST al GET al
// que se redirige (Post/Redirect/Get), serializados en la sesión del servidor.

/// <summary>Acceso: el usuario escrito (se conserva; la clave nunca), el mensaje y el campo con error (<c>usuario</c> o <c>clave</c>).</summary>
public sealed record LoginModelo(string Usuario, string? Error, string? Invalido);

/// <summary>Menú: nombre y apellido paterno del empleado de la sesión, para el saludo.</summary>
public sealed record MenuModelo(string? Nombre, string? Paterno);

/// <summary>Página de último recurso: solo el mensaje.</summary>
public sealed record ErrorModelo(string Mensaje);

/// <summary>
/// Depósito o retiro: lo fijo de la pantalla (título, botón, ruta), lo escrito, el mensaje con el campo marcado y, tras un
/// éxito, la tarjeta del movimiento (con los campos vacíos).
/// </summary>
public sealed record CuentaModelo(string Titulo, string Boton, string Accion, string Cuenta, string Importe, string? Error,
    string? Invalido, DatosMovimiento? Tarjeta);

/// <summary>
/// Transferencia: lo escrito, el mensaje (o el éxito) con el campo marcado y, tras un éxito, las dos tarjetas: el origen como
/// salida y el destino como ingreso.
/// </summary>
public sealed record TransferenciaModelo(string Origen, string Destino, string Importe, string? Error, string? Exito,
    string? Invalido, DatosMovimiento? TarjetaOrigen, DatosMovimiento? TarjetaDestino);

/// <summary>
/// Consultar movimientos: la cuenta escrita, el mensaje con el campo marcado, el aviso de «sin movimientos» (no es un error) o
/// la tabla de la cuenta consultada.
/// </summary>
public sealed record MovimientosModelo(string Cuenta, string? Error, string? Invalido, string? SinMovimientos,
    string? CuentaConsultada, TablaMovimientos? Tabla);

/// <summary>
/// Lo que la página muestra en la tabla de movimientos: columnas, alineación y filas ya con el formato de presentación (fecha
/// <c>dd/MM/yyyy</c>, acción <c>Ingreso</c>/<c>Salida</c>, importe <c>$1,250.00</c>). La columna «Cuenta de referencia» solo
/// existe si algún movimiento la tiene. Las filas conservan el orden del servidor.
/// </summary>
public sealed record TablaMovimientos(IReadOnlyList<string> Columnas, IReadOnlyList<bool> AlDerecha,
    IReadOnlyList<IReadOnlyList<string>> Filas)
{
    public int Cantidad => Filas.Count;

    public static TablaMovimientos De(IReadOnlyList<FilaMovimiento> movimientos)
    {
        bool conReferencia = movimientos.Any(m => !string.IsNullOrWhiteSpace(m.CuentaReferencia));
        List<string> columnas =
            [Textos.Numero, Textos.Fecha, Textos.Tipo, Textos.Accion, Textos.Importe, Textos.EmpleadoColumna];
        List<bool> alDerecha = [true, false, false, false, true, false];
        if (conReferencia)
        {
            columnas.Add(Textos.CuentaReferencia);
            alDerecha.Add(false);
        }

        var filas = new List<IReadOnlyList<string>>();
        foreach (FilaMovimiento m in movimientos)
        {
            List<string> fila = [m.NumeroTexto, m.FechaTexto, m.TipoTexto, m.AccionTexto, m.ImporteTexto, m.EmpleadoTexto];
            if (conReferencia)
            {
                fila.Add(m.CuentaReferenciaTexto);
            }
            filas.Add(fila);
        }
        return new TablaMovimientos(columnas, alDerecha, filas);
    }
}
