namespace ec.edu.monster.vista;

/// <summary>
/// Pantallas que la ventana principal muestra. El acceso usa la disposición dividida (panel de marca + tarjeta del
/// formulario); las demás, la barra lateral y el encabezado de la aplicación (§S8).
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
    /// <summary>Solo el login usa la disposición dividida.</summary>
    public static bool EsAcceso(this Pantalla pantalla) => pantalla == Pantalla.Login;

    /// <summary>
    /// La tabla de movimientos ocupa el ancho completo y va arriba de la ventana; el resto de las pantallas se centran
    /// en vertical (PANTALLAS.md §1).
    /// </summary>
    public static bool VaArriba(this Pantalla pantalla) => pantalla == Pantalla.Movimientos;

    /// <summary>
    /// Ancho máximo del contenido centrado: 480 en formularios, 640 en el menú y la transferencia, y todo el ancho
    /// disponible (infinito) en la tabla de movimientos (§7.0).
    /// </summary>
    public static double AnchoContenido(this Pantalla pantalla) => pantalla switch
    {
        Pantalla.Deposito or Pantalla.Retiro => 480,
        Pantalla.Menu or Pantalla.Transferencia => 640,
        Pantalla.Movimientos => double.PositiveInfinity,
        _ => 420
    };
}
