using ec.edu.monster.api.contrato;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using Microsoft.Extensions.Logging;

namespace ec.edu.monster.api;

public class ManejadorErrores
{
    private static readonly ILogger Logger =
        LoggerFactory.Create(b => b.AddConsole()).CreateLogger(typeof(ManejadorErrores).FullName!);

    private readonly RequestDelegate _siguiente;

    public ManejadorErrores(RequestDelegate siguiente)
    {
        _siguiente = siguiente;
    }

    public async Task InvokeAsync(HttpContext contexto)
    {
        try
        {
            await _siguiente(contexto);
        }
        catch (Exception e) when (!contexto.Response.HasStarted)
        {
            contexto.Response.Clear();
            await Responder(contexto, Clasificar(e));
            return;
        }
        
        HttpResponse respuesta = contexto.Response;
        if (!respuesta.HasStarted && respuesta.StatusCode >= 400
            && respuesta.ContentLength is null && respuesta.ContentType is null)
        {
            await Responder(contexto, DeEstado(respuesta.StatusCode));
        }
    }

    public static ExcepcionMonster Clasificar(Exception excepcion)
    {
        switch (excepcion)
        {
            case ExcepcionMonster monster:
                return monster;
            case BadHttpRequestException mala:
                return DeEstado(mala.StatusCode);
            default:
                Logger.LogError(excepcion, "Error inesperado en la API");
                return new ExcepcionMonster(CodigoError.ERR_500);
        }
    }

    public static ExcepcionMonster DeEstado(int estado) => estado switch
    {
        404 => new ExcepcionMonster(CodigoError.ERR_404),
        405 => new ExcepcionMonster(CodigoError.ERR_405),
        415 => new ExcepcionMonster(CodigoError.ERR_415),
        >= 400 and < 500 => new ExcepcionMonster(CodigoError.DATA_001, ConvencionRest.MensajeCuerpoInvalido),
        _ => new ExcepcionMonster(CodigoError.ERR_500)
    };

    private static async Task Responder(HttpContext contexto, ExcepcionMonster error)
    {
        var cuerpo = new RespuestaBase();
        cuerpo.AplicarEnvoltura(EstadoResultado.ERROR.ToString(), error.Codigo, error.Message);
        await RespuestasHttp.De(cuerpo).ExecuteAsync(contexto);
    }
}
