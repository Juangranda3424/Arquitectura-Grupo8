using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.modelo;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Filters;
using Microsoft.AspNetCore.Mvc.ModelBinding;
using Microsoft.AspNetCore.Mvc.ViewFeatures;

namespace ec.edu.monster.mashup.controlador;

/// <summary>
/// Protege las pantallas del Mashup: cabeceras de seguridad, sesión iniciada, rol y tratamiento de los errores del
/// servidor que la pantalla no resuelve por sí misma.
/// </summary>
[AttributeUsage(AttributeTargets.Class)]
public sealed class FiltroMashupAttribute : ActionFilterAttribute
{
    public const string Contexto = "mashup";
    public const string SinPermiso = "No tiene permiso para realizar esta acción.";
    private const string ErrorGeneral = "No fue posible procesar la solicitud. Inténtelo más tarde.";

    public bool SoloCliente { get; set; }
    public bool SoloAdmin { get; set; }

    public override void OnActionExecuting(ActionExecutingContext contexto)
    {
        HttpContext http = contexto.HttpContext;
        var cabeceras = http.Response.Headers;
        cabeceras.CacheControl = "no-store";
        cabeceras.XContentTypeOptions = "nosniff";
        cabeceras.XFrameOptions = "DENY";
        cabeceras["Referrer-Policy"] = "strict-origin-when-cross-origin";

        ContextoMashup? sesion = http.RequestServices.GetRequiredService<SesionesMashup>().Actual(http);
        if (sesion is null)
        {
            contexto.Result = new RedirectResult("~/mashup/login");
        }
        else if ((SoloCliente && sesion.Usuario.Rol != "CLIENTE") || (SoloAdmin && !sesion.Usuario.EsAdmin))
        {
            contexto.Result = VistaError(http, 403, SinPermiso);
        }
        else
        {
            http.Items[Contexto] = sesion;
        }
    }

    public override void OnActionExecuted(ActionExecutedContext contexto)
    {
        if (contexto.Exception is null || contexto.ExceptionHandled)
        {
            return;
        }
        HttpContext http = contexto.HttpContext;
        var error = contexto.Exception as ExcepcionServicio;
        if (error?.Codigo == "AUTH-001")
        {
            http.RequestServices.GetRequiredService<SesionesMashup>().Cerrar(http);
            contexto.Result = new RedirectResult("~/mashup/login?invalida=1");
        }
        else if (error?.Codigo == "PERM-001")
        {
            contexto.Result = VistaError(http, 403, SinPermiso);
        }
        else
        {
            if (error is null)
            {
                http.RequestServices.GetRequiredService<ILogger<FiltroMashupAttribute>>()
                    .LogError(contexto.Exception, "Error inesperado en el Mashup");
            }
            contexto.Result = VistaError(http, error is null ? 500 : 502, error?.Message ?? ErrorGeneral);
        }
        contexto.ExceptionHandled = true;
    }

    public static ViewResult VistaError(HttpContext http, int estado, string detalle) => new()
    {
        ViewName = "mashup/Error",
        StatusCode = estado,
        ViewData = new ViewDataDictionary(new EmptyModelMetadataProvider(), new ModelStateDictionary())
        {
            Model = new ErrorMashupModelo(detalle)
        }
    };
}
