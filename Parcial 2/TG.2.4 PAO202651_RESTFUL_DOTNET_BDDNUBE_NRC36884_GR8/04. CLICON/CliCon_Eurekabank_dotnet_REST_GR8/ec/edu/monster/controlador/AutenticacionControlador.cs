using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Inicio y cierre de sesión.</summary>
public class AutenticacionControlador : ControladorBase
{
    private readonly AutenticacionVista _vista;
    private readonly AutenticacionServicio _servicio;

    public AutenticacionControlador(AutenticacionVista vista, AutenticacionServicio servicio) : base(vista)
    {
        _vista = vista;
        _servicio = servicio;
    }

    /// <summary>Portada de arranque (monograma y marca del Grupo 8); se invoca una vez antes del bucle.</summary>
    public void MostrarPortada() => _vista.MostrarPortada();

    /// <summary>Pantalla de inicio: iniciar sesión o salir.</summary>
    public async Task<Resultado> IniciarAsync()
    {
        if (_vista.ElegirInicio() < 0)
        {
            return Resultado.Salir;
        }

        _vista.MostrarFormulario();
        string usuario = _vista.PedirUsuario();
        if (Vacio(usuario))
        {
            return Fallo(Textos.CampoObligatorio(Textos.Usuario));
        }
        string clave = _vista.PedirClave();
        if (Vacio(clave))
        {
            return Fallo(Textos.CampoObligatorio(Textos.Clave));
        }

        _vista.Mostrar(Textos.IniciandoSesion);
        try
        {
            await _servicio.IniciarSesionAsync(usuario, clave);
            return Resultado.SesionIniciada;
        }
        catch (ExcepcionServicio e)
        {
            return Fallo(e.Message);
        }
        catch (Exception e) when (EsInesperado(e))
        {
            return Fallo(Textos.ErrorInesperado);
        }
    }

    public Resultado CerrarSesion()
    {
        _servicio.CerrarSesion();
        _vista.Mostrar(Textos.SesionCerrada);
        return Resultado.SesionCerrada;
    }

    /// <summary>Limpia la sesión y avisa que debe iniciar de nuevo (AUTH-001 durante una operación).</summary>
    public Resultado SesionNoValida()
    {
        _servicio.CerrarSesion();
        _vista.MostrarError(Textos.SesionNoValida);
        return Resultado.SesionCerrada;
    }

    /// <summary>Un login fallido no pausa: vuelve directo al inicio con el mensaje a la vista.</summary>
    private Resultado Fallo(string mensaje)
    {
        _vista.MostrarError(mensaje);
        return Resultado.SesionNoIniciada;
    }
}
