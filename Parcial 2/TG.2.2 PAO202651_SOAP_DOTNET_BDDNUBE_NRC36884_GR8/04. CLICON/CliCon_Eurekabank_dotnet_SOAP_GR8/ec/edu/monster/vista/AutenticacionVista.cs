namespace ec.edu.monster.vista;

/// <summary>
/// Pantalla de inicio (iniciar sesión, cambiar de tema o salir) y formulario de login. Las claves se muestran en texto
/// plano al digitarlas: es una limitación del cliente de consola (decisión del 2026-10-26).
/// </summary>
public class AutenticacionVista : VistaBase
{
    /// <returns>0 si elige iniciar sesión, -1 si elige salir.</returns>
    public virtual int ElegirInicio()
    {
        MostrarTitulo(Textos.NombreAplicacion);
        if (!Consola.Color)
        {
            return Elegir("", [Textos.IniciarSesion], Textos.Salir);
        }

        // Con la interfaz en color la pantalla de acceso lleva la marca del grupo y la opción de tema.
        while (true)
        {
            int opcion = Elegir(Textos.MarcaCabecera, Marca.Acceso(), [Textos.IniciarSesion, Textos.OpcionTema],
                Textos.Salir);
            if (opcion != 1)
            {
                return opcion;
            }
            Consola.CambiarTema();
            Marca.Portada();
            MostrarExito(Marca.TemaActual());
        }
    }

    public virtual void MostrarFormulario()
    {
        MostrarTitulo(Textos.TituloLogin);
        if (Consola.Color)
        {
            Mostrar(Textos.AyudaLogin);
        }
    }

    public virtual string PedirUsuario() => Pedir(Textos.Usuario);

    public virtual string PedirClave() => Pedir(Textos.Clave);
}
