namespace ec.edu.monster.vista;

/// <summary>
/// Pantalla de inicio (iniciar sesión, cambiar de tema o salir) y formulario de login. Las claves se muestran en texto
/// plano al digitarlas: es una limitación del cliente de consola (decisión del 2026-10-26).
/// La opción de tema no es una operación: se resuelve dentro de la vista y vuelve a dibujar la pantalla.
/// </summary>
public class AutenticacionVista : VistaBase
{
    /// <returns>0 si elige iniciar sesión, -1 si elige salir.</returns>
    public virtual int ElegirInicio()
    {
        while (true)
        {
            int opcion = Elegir(Textos.Cabecera, Marca.Cabecera(),
                [Textos.IniciarSesion, Textos.OpcionTema], Textos.Salir);
            if (opcion == 1)
            {
                Consola.CambiarTema();
                Marca.Portada();
                MostrarExito(Marca.TemaActual());
                continue;
            }
            return opcion == 0 ? 0 : -1;
        }
    }

    public virtual void MostrarFormulario()
    {
        MostrarTitulo(Textos.TituloLogin);
        Mostrar(Textos.AyudaLogin);
    }

    public virtual string PedirUsuario() => Pedir(Textos.Usuario);

    public virtual string PedirClave() => Pedir(Textos.Clave);
}
