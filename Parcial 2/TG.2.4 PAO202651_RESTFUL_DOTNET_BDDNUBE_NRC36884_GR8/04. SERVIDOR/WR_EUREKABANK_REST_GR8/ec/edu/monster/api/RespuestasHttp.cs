using System.Text.Encodings.Web;
using System.Text.Json;
using System.Text.Json.Serialization;
using ec.edu.monster.api.contrato;

namespace ec.edu.monster.api;

public sealed class RespuestasHttp : IResult
{
    private const int NoAutorizado = 401;

    public static readonly JsonSerializerOptions Opciones = new()
    {
        DefaultIgnoreCondition = JsonIgnoreCondition.WhenWritingNull,
        Encoder = JavaScriptEncoder.UnsafeRelaxedJsonEscaping
    };

    public RespuestaBase Cuerpo { get; }
    public int Http { get; }

    private RespuestasHttp(RespuestaBase cuerpo)
    {
        Cuerpo = cuerpo;
        Http = CodigoHttp.DeRespuesta(cuerpo.Estado, cuerpo.Codigo);
    }

    public static RespuestasHttp De(RespuestaBase respuesta) => new(respuesta);
    
    public string Json() => JsonSerializer.Serialize(Cuerpo, Cuerpo.GetType(), Opciones);

    public async Task ExecuteAsync(HttpContext contexto)
    {
        HttpResponse respuesta = contexto.Response;
        respuesta.StatusCode = Http;
        respuesta.ContentType = ConvencionRest.JsonUtf8;
        if (Http == NoAutorizado)
        {
            respuesta.Headers.WWWAuthenticate = ConvencionRest.DesafioBasic;
        }
        await respuesta.WriteAsync(Json());
    }
}
