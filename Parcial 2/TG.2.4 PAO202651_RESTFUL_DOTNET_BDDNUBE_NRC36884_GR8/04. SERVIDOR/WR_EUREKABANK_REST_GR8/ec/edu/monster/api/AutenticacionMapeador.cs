using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using ec.edu.monster.api.contrato;

namespace ec.edu.monster.api;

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
