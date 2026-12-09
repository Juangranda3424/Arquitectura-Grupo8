namespace ec.edu.monster.vista;

/// <summary>
/// Pantallas que la ventana principal muestra. El acceso usa la pantalla dividida (panel de marca + tarjeta del
/// formulario); las demás, la barra lateral con la cabecera y el contenido (S8).
/// </summary>
public enum Pantalla
{
    Login,
    Menu,
    Deposito,
    Retiro,
    Transferencia,
    Movimientos
}

public static class PantallaExtensiones
{
    /// <summary>Solo el login usa la disposición dividida del acceso.</summary>
    public static bool EsAcceso(this Pantalla pantalla) => pantalla == Pantalla.Login;

    /// <summary>
    /// La tabla de movimientos ocupa el alto disponible y va arriba; el resto de las pantallas se centran en vertical.
    /// </summary>
    public static bool VaArriba(this Pantalla pantalla) => pantalla == Pantalla.Movimientos;

    /// <summary>
    /// Ancho máximo del contenido centrado: dos columnas (formulario y resultado) en depósito y retiro, una columna
    /// amplia en el menú y la transferencia, y todo el ancho disponible en la tabla de movimientos.
    /// </summary>
    public static double AnchoContenido(this Pantalla pantalla) => pantalla switch
    {
        Pantalla.Deposito or Pantalla.Retiro => 900,
        Pantalla.Menu or Pantalla.Transferencia => 1040,
        Pantalla.Movimientos => double.PositiveInfinity,
        _ => 420
    };
}
