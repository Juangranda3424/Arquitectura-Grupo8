using System.Text.Json;
using ec.edu.monster.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.vista;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Agencias: se consultan al servidor y se entregan a la página del mapa como una llamada JavaScript.</summary>
public class AgenciasMashupControlador(MashupServicio servicio, Action alSesionNoValida)
    : ControladorBase(alSesionNoValida)
{
    private string? _guion;

    /// <summary>Lo que la vista debe ejecutar en el mapa; null mientras no haya respuesta.</summary>
    public string? Guion
    {
        get => _guion;
        private set => Asignar(ref _guion, value);
    }

    public async Task CargarAsync()
    {
        await EjecutarAsync(TextosMashup.Consultando, servicio.AgenciasAsync,
            agencias => Guion = Llamada("cargarAgencias", agencias));
        if (Estado == EstadoZona.Error)
        {
            Guion = Llamada("errorAgencias", Mensaje);
        }
    }

    // El serializador escapa los caracteres que podrían salirse del literal de JavaScript
    private static string Llamada<T>(string funcion, T dato) =>
        "if (window.EurekaMapa) { EurekaMapa." + funcion + "(" +
        JsonSerializer.Serialize(dato, JsonSerializerOptions.Web) + "); }";

    public override void AlMostrar()
    {
        base.AlMostrar();
        Guion = null;
    }
}
