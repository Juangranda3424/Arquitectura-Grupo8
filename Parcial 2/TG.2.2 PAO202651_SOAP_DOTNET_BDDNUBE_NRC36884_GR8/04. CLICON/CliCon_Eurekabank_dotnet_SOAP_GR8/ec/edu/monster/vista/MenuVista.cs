namespace ec.edu.monster.vista;

/// <summary>
/// Menú principal: muestra el empleado de la sesión y las operaciones, con la numeración de la especificación
/// (1 Depósito, 2 Retiro, 3 Transferencia, 4 Consultar movimientos, 0 Cerrar sesión).
/// </summary>
public class MenuVista : VistaBase
{
    /// <param name="empleado">Texto del empleado en sesión.</param>
    /// <returns>0 a 3 para la operación elegida, -1 si elige cerrar sesión.</returns>
    public virtual int ElegirOperacion(string empleado)
    {
        MostrarTitulo(Textos.TituloMenu);
        Mostrar(empleado);
        return Elegir("",
            [Textos.OpcionDeposito, Textos.OpcionRetiro, Textos.OpcionTransferencia, Textos.OpcionMovimientos],
            Textos.CerrarSesion);
    }
}
