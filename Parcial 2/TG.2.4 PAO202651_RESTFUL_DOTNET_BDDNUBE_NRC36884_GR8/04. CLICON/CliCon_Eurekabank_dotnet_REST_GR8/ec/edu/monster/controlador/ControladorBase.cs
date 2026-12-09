using ec.edu.monster.excepciones;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Utilidades comunes de los controladores: validación de vacíos y traducción de fallos a mensajes.</summary>
public abstract class ControladorBase
{
    /// <summary>Código del servidor para credenciales inválidas; durante una operación significa sesión no válida.</summary>
    protected const string Auth001 = "AUTH-001";

    private readonly VistaBase _vista;

    protected ControladorBase(VistaBase vista)
    {
        _vista = vista;
    }

    protected static bool Vacio(string? valor) => string.IsNullOrWhiteSpace(valor);

    /// <summary>
    /// Un error inesperado de una operación se informa y la operación termina. El cierre de la entrada
    /// (<see cref="EndOfStreamException"/>) NO es un error inesperado: debe llegar al bucle principal, que termina el
    /// programa en silencio (Anexo A de COMPARTIR_CLIENTE.md).
    /// </summary>
    protected static bool EsInesperado(Exception e) => e is not EndOfStreamException;

    /// <summary>Muestra el error, espera Enter y da por terminada la operación.</summary>
    protected Resultado TerminarConError(string mensaje)
    {
        _vista.MostrarError(mensaje);
        _vista.Pausar();
        return Resultado.OperacionTerminada;
    }

    /// <summary>Campo obligatorio vacío: cancela la operación con el mensaje de la especificación.</summary>
    protected Resultado CampoObligatorio(string etiqueta) => TerminarConError(Textos.CampoObligatorio(etiqueta));

    protected Resultado Manejar(ExcepcionServicio e)
    {
        if (e.Codigo == Auth001)
        {
            return Resultado.SesionInvalida;
        }
        return TerminarConError(e.Message);
    }

    protected Resultado Inesperado() => TerminarConError(Textos.ErrorInesperado);
}
