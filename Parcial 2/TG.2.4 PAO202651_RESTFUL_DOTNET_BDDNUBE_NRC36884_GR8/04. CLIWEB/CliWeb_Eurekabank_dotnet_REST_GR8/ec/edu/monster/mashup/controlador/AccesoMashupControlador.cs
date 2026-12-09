using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.modelo;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Entrada y salida del Mashup (únicas rutas sin sesión).</summary>
public class AccesoMashupControlador(IMashupCliente cliente, SesionesMashup sesiones) : ControladorBase
{
    [HttpGet("mashup/login")]
    public IActionResult Login(string? salida, string? invalida)
    {
        if (sesiones.Actual(HttpContext) is not null)
        {
            return Redirect("~/mashup/dashboard");
        }
        Response.Headers.CacheControl = "no-store";
        return View("mashup/Login", new LoginMashupModelo("",
            invalida == "1" ? "Su sesión ya no es válida, inicie sesión nuevamente" : null,
            salida == "1" ? "Sesión cerrada correctamente" : null));
    }

    [HttpPost("mashup/login")]
    public async Task<IActionResult> Autenticar([FromForm] string? username, [FromForm] string? password)
    {
        string nombre = Texto(username);
        string clave = password ?? "";
        if (nombre.Length == 0 || clave.Length == 0)
        {
            return Rechazar(nombre, "Ingrese el usuario y la contraseña");
        }
        try
        {
            SesionDto usuario = await cliente.LoginAsync(nombre, clave);
            sesiones.Iniciar(HttpContext, usuario, new AccesoMashup(nombre, clave));
            return Redirect("~/mashup/dashboard");
        }
        catch (ExcepcionServicio e)
        {
            return Rechazar(nombre, e.Message);
        }
    }

    [HttpPost("mashup/logout")]
    public IActionResult Salir()
    {
        sesiones.Cerrar(HttpContext);
        return Redirect("~/mashup/login?salida=1");
    }

    // La clave nunca vuelve a la página.
    private ViewResult Rechazar(string usuario, string error) =>
        View("mashup/Login", new LoginMashupModelo(usuario, error, null));
}
