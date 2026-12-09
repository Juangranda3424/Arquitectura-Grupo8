namespace ec.edu.monster.vista;

/// <summary>Pantallas que la página principal muestra, una a la vez.</summary>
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
    /// <summary>
    /// Solo el acceso lleva la imagen como cabecera de su formulario; en las demás la imagen es el fondo fijo de la
    /// página (CLIENT_STYLES_DOTNET.md §6).
    /// </summary>
    public static bool EsAcceso(this Pantalla pantalla) => pantalla == Pantalla.Login;

    /// <summary>La lista de movimientos se ubica arriba; el resto de las pantallas se centran en vertical (§7.0).</summary>
    public static bool VaArriba(this Pantalla pantalla) => pantalla == Pantalla.Movimientos;
}
