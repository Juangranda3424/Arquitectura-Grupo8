using System.Text.Json;
using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador;

/// <summary>
/// Base de los controladores de pantalla (ARQUITECTURA_CLIENTE.md §4.6, web). Las clases se llaman <c>XxxControlador</c> (la
/// convención del equipo), no <c>XxxController</c>: el atributo <see cref="ControllerAttribute"/>, que heredan, hace que MVC
/// las reconozca. Las rutas se declaran con atributos en cada controlador. Quien llama al servidor es el controlador, nunca
/// el navegador.
/// </summary>
[Controller]
public abstract class ControladorBase : Controller
{
    /// <summary>Clave en <c>TempData</c> del aviso de una sola lectura para el login (p. ej. sesión no válida).</summary>
    public const string ClaveAviso = "aviso";

    /// <summary>Código del servidor para credenciales inválidas; durante una operación significa sesión no válida.</summary>
    protected const string Auth001 = "AUTH-001";

    /// <summary>Texto sin espacios en los extremos; nulo se trata como vacío.</summary>
    protected static string Texto(string? valor) => valor?.Trim() ?? "";

    protected static bool Vacio(string? valor) => string.IsNullOrWhiteSpace(valor);

    /// <summary>
    /// Deja en la sesión del servidor lo que la siguiente petición <c>GET</c> mostrará una sola vez (Post/Redirect/Get):
    /// recargar la página no repite la operación. Nunca lleva una clave.
    /// </summary>
    protected void GuardarFlash<T>(T modelo) => TempData[ClaveFlash<T>()] = JsonSerializer.Serialize(modelo);

    /// <summary>Lo guardado por <see cref="GuardarFlash{T}"/>, que se borra al leerlo; <c>null</c> si no hay nada.</summary>
    protected T? TomarFlash<T>() where T : class =>
        TempData[ClaveFlash<T>()] is string json ? JsonSerializer.Deserialize<T>(json) : null;

    /// <summary>
    /// El servidor no reconoce al empleado (<c>AUTH-001</c> en una operación): se cierra su sesión y se vuelve al login con el
    /// aviso.
    /// </summary>
    protected IActionResult SesionNoValida(ContextosEmpleado contextos)
    {
        contextos.Cerrar(HttpContext);
        TempData[ClaveAviso] = Textos.SesionNoValida;
        return Redirect("~/login");
    }

    private static string ClaveFlash<T>() => "flash:" + typeof(T).Name;
}
