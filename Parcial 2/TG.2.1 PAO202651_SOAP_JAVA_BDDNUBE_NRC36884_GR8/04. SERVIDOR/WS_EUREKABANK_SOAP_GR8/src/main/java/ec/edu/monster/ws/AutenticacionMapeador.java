package ec.edu.monster.ws;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.ws.contrato.RespuestaLogin;

/**
 * Convierte el Resultado del login en el tipo de contrato.
 */
public final class AutenticacionMapeador {

    private AutenticacionMapeador() {
    }

    public static RespuestaLogin aRespuestaLogin(Resultado<Empleado> resultado) {
        RespuestaLogin respuesta = new RespuestaLogin();
        respuesta.aplicarEnvoltura(resultado.estado().name(), resultado.codigo(), resultado.mensaje());
        Empleado empleado = resultado.datos();
        if (empleado != null) {
            respuesta.cargarDatos(empleado.codigo(), empleado.paterno(), empleado.materno(),
                    empleado.nombre(), empleado.ciudad(), empleado.direccion(), empleado.usuario());
        }
        return respuesta;
    }
}
