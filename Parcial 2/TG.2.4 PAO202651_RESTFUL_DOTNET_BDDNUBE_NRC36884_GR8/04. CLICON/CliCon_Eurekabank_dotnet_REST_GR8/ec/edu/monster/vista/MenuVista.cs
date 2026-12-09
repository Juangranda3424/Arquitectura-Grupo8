namespace ec.edu.monster.vista;

/// <summary>
/// Menú principal: muestra la tarjeta del empleado en sesión y las operaciones, con la numeración de la especificación
/// (1 Depósito, 2 Retiro, 3 Transferencia, 4 Consultar movimientos, 0 Cerrar sesión). La opción 5 cambia el tema
/// claro/oscuro y no es una operación: se resuelve dentro de la vista.
/// </summary>
public class MenuVista : VistaBase
{
    /// <param name="empleado">Texto del empleado en sesión.</param>
    /// <returns>0 a 3 para la operación elegida, -1 si elige cerrar sesión.</returns>
    public virtual int ElegirOperacion(string empleado)
    {
        Marca.Sesion(empleado);
        while (true)
        {
            int opcion = Elegir(Textos.TituloMenu,
                [Textos.OpcionDeposito, Textos.OpcionRetiro, Textos.OpcionTransferencia, Textos.OpcionMovimientos,
                    Textos.OpcionTema],
                Textos.CerrarSesion);
            if (opcion == 4)
            {
                Consola.CambiarTema();
                Marca.Portada();
                MostrarExito(Marca.TemaActual());
                Marca.Sesion(empleado);
                continue;
            }
            return opcion;
        }
    }
}
