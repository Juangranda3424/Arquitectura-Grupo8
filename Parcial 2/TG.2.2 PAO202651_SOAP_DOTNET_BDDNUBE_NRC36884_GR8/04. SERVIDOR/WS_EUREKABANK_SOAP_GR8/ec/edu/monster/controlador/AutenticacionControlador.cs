using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.servicios;

namespace ec.edu.monster.controlador;

/// <summary>
/// Valida la forma de las entradas del login y delega en el servicio.
/// </summary>
public class AutenticacionControlador : ControladorBase
{
    private readonly AutenticacionServicio _autenticacionServicio;

    public AutenticacionControlador(AutenticacionServicio autenticacionServicio)
    {
        _autenticacionServicio = autenticacionServicio;
    }

    public Resultado<Empleado> Login(string? usuario, string? clave) =>
        Ejecutar(() =>
        {
            string usuarioValido = ValidadorForma.TextoHasta(usuario, "usuario", Empleado.LongitudMaximaUsuario);
            string claveValida = ValidadorForma.TextoHasta(clave, "clave", Empleado.LongitudMaximaClave);
            return _autenticacionServicio.Login(usuarioValido, claveValida);
        });
}
