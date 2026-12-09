using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Filters;

namespace ec.edu.monster.controlador;

/// <summary>
/// Las pantallas del empleado solo se ven con la sesión iniciada: sin ella se redirige al login. Si el navegador traía la
/// cookie de una sesión que ya venció, el login muestra el aviso de sesión no válida. Tampoco se guardan en caché, para que
/// «Atrás» tras cerrar sesión no las muestre. Se pone en cada controlador protegido (todo menos el login).
/// </summary>
[AttributeUsage(AttributeTargets.Class | AttributeTargets.Method)]
public sealed class ExigirSesionAttribute : ActionFilterAttribute
{
    public override void OnActionExecuting(ActionExecutingContext contexto)
    {
        HttpContext http = contexto.HttpContext;
        var contextos = http.RequestServices.GetRequiredService<ContextosEmpleado>();

        if (!contextos.HayEmpleado(http))
        {
            if (http.Request.Cookies.ContainsKey(Aplicacion.CookieSesion) && contexto.Controller is Controller controlador)
            {
                controlador.TempData[ControladorBase.ClaveAviso] = Textos.SesionNoValida;
            }
            contexto.Result = new RedirectResult("~/login");
            return;
        }
        http.Response.Headers.CacheControl = "no-store";
    }
}
