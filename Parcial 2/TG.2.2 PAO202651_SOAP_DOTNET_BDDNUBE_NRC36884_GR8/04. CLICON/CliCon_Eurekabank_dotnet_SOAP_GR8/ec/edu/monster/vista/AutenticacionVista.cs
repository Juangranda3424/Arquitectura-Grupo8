namespace ec.edu.monster.vista;

/// <summary>
/// Pantalla de inicio (iniciar sesión o salir) y formulario de login. Las claves se muestran en texto plano al
/// digitarlas: es una limitación del cliente de consola (decisión del 2026-10-26).
/// </summary>
public class AutenticacionVista : VistaBase
{
    /// <returns>0 si elige iniciar sesión, -1 si elige salir.</returns>
    public virtual int ElegirInicio()
    {
        MostrarTitulo(Textos.NombreAplicacion);
        return Elegir("", [Textos.IniciarSesion], Textos.Salir);
    }

    public virtual void MostrarFormulario() => MostrarTitulo(Textos.TituloLogin);

    public virtual string PedirUsuario() => Pedir(Textos.Usuario);

    public virtual string PedirClave() => Pedir(Textos.Clave);
}
