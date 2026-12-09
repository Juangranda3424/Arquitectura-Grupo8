package ec.edu.monster.ws;

import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.ws.generado.autenticacion.RespuestaLogin;
import ec.edu.monster.ws.generado.autenticacion.ServicioAutenticacion;
import ec.edu.monster.ws.generado.autenticacion.ServicioAutenticacion_Service;

/**
 * Implementación SOAP de {@link AutenticacionCliente}: envuelve el proxy que genera {@code wsimport}, copia la
 * respuesta generada a un DTO propio y traduce los fallos de red a {@code RED}.
 */
public final class AutenticacionClienteWS implements AutenticacionCliente {

    private final ServicioAutenticacion puerto;

    public AutenticacionClienteWS(ServicioAutenticacion puerto) {
        this.puerto = puerto;
    }

    /** Cliente listo para usar: puerto generado con la URL completa y los tiempos límite configurados. */
    public static AutenticacionCliente crear() {
        return new AutenticacionClienteWS(ConfiguracionServicio.configurar(
                new ServicioAutenticacion_Service().getServicioAutenticacionPort(),
                ConfiguracionServicio.urlAutenticacion()));
    }

    @Override
    public RespuestaLoginDto login(String usuario, String clave) {
        return TraductorRed.llamar(() -> convertir(puerto.login(usuario, clave)));
    }

    private static RespuestaLoginDto convertir(RespuestaLogin r) {
        if (r == null) {
            return null;
        }
        RespuestaLoginDto dto = new RespuestaLoginDto();
        dto.setEstado(r.getEstado());
        dto.setCodigo(r.getCodigo());
        dto.setMensaje(r.getMensaje());
        dto.setCodigoEmpleado(r.getCodigoEmpleado());
        dto.setPaterno(r.getPaterno());
        dto.setMaterno(r.getMaterno());
        dto.setNombre(r.getNombre());
        dto.setCiudad(r.getCiudad());
        dto.setDireccion(r.getDireccion());
        dto.setUsuario(r.getUsuario());
        return dto;
    }
}
