using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.ws.contrato;

namespace ec.edu.monster.ws;

/// <summary>
/// Convierte el Resultado del login en el tipo de contrato.
/// </summary>
public static class AutenticacionMapeador
{
    public static RespuestaLogin ARespuestaLogin(Resultado<Empleado> resultado)
    {
        var respuesta = new RespuestaLogin();
        respuesta.AplicarEnvoltura(resultado.Estado.ToString(), resultado.Codigo, resultado.Mensaje);
        Empleado? empleado = resultado.Datos;
        if (empleado is not null)
        {
            respuesta.CargarDatos(empleado.Codigo, empleado.Paterno, empleado.Materno,
                empleado.Nombre, empleado.Ciudad, empleado.Direccion, empleado.Usuario);
        }
        return respuesta;
    }
}
