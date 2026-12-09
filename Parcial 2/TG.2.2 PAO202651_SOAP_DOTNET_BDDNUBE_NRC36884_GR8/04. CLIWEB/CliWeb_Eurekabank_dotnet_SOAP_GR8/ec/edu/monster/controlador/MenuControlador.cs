using ec.edu.monster.vista;
using Microsoft.AspNetCore.Mvc;

namespace ec.edu.monster.controlador;

/// <summary>Menú principal (<c>/menu</c>): saluda al empleado de esta sesión. Las opciones son enlaces; no llama al servidor SOAP.</summary>
[ExigirSesion]
public class MenuControlador(ContextosEmpleado contextos) : ControladorBase
{
    [HttpGet("menu")]
    public IActionResult Menu()
    {
        var sesion = contextos.Obtener(HttpContext).Sesion;
        return View("Menu", new MenuModelo(sesion.Nombre, sesion.Paterno));
    }
}
