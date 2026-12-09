using ec.edu.monster.excepciones;
using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador;

/// <summary>
/// Acceso. <c>GET /login</c> muestra el formulario (o redirige al menú si ya hay sesión), <c>POST /login</c> autentica y
/// <c>POST /logout</c> cierra la sesión (sin mensaje). En el login <c>AUTH-001</c> es una credencial inválida: se muestra su
/// mensaje, la clave nunca vuelve a la página y el usuario se conserva.
/// </summary>
public class AutenticacionControlador(ContextosEmpleado contextos, ILogger<AutenticacionControlador> registro) : ControladorBase
{
    public const string CampoUsuario = "usuario";
    public const string CampoClave = "clave";

    /// <summary>La raíz lleva al acceso, como la página de bienvenida del cliente Java.</summary>
    [HttpGet("/")]
    public IActionResult Raiz() => Redirect("~/login");

    [HttpGet("login")]
    public IActionResult Login()
    {
        if (contextos.HayEmpleado(HttpContext))
        {
            return Redirect("~/menu");
        }
        return View("Login", new LoginModelo("", TempData[ClaveAviso] as string, null));
    }

    [HttpPost("login")]
    public async Task<IActionResult> Autenticar([FromForm] string? usuario, [FromForm] string? clave)
    {
        string nombre = Texto(usuario);
        string secreto = clave ?? "";   // la clave nunca se devuelve a la página
        if (Vacio(nombre))
        {
            return Rechazar(nombre, Textos.CampoObligatorio(Textos.Usuario), CampoUsuario);
        }
        if (Vacio(secreto))
        {
            return Rechazar(nombre, Textos.CampoObligatorio(Textos.Clave), CampoClave);
        }

        try
        {
            await contextos.Obtener(HttpContext).Autenticacion.IniciarSesionAsync(nombre, secreto);
        }
        catch (ExcepcionServicio e)
        {
            return Rechazar(nombre, e.Message, null);
        }
        catch (Exception e)
        {
            registro.LogError(e, "Error inesperado en /login");
            return Rechazar(nombre, Textos.ErrorInesperado, null);
        }
        contextos.Renovar(HttpContext);   // identificador nuevo tras autenticar: evita la fijación de sesión
        return Redirect("~/menu");
    }

    [HttpGet("logout")]
    public IActionResult SalirGet() => Redirect("~/login");

    [HttpPost("logout")]
    public IActionResult Salir()
    {
        contextos.Cerrar(HttpContext);
        Response.Cookies.Delete(Aplicacion.CookieSesion);   // para que el login no la tome por una sesión vencida
        return Redirect("~/login");
    }

    private ViewResult Rechazar(string usuario, string mensaje, string? invalido) =>
        View("Login", new LoginModelo(usuario, mensaje, invalido));
}
