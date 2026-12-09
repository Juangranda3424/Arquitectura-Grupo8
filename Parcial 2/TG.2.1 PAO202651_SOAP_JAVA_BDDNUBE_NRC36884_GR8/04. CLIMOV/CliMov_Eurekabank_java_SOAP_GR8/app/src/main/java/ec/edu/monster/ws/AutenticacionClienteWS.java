package ec.edu.monster.ws;

import ec.edu.monster.dto.RespuestaLoginDto;
import org.w3c.dom.Element;

/**
 * Implementación SOAP de {@link AutenticacionCliente} para Android (sin JAX-WS ni proxy generado): arma el sobre con
 * {@link ClienteSoapHttp}, copia la respuesta a un DTO propio leyendo por nombre local y deja los fallos de red como
 * {@code RED} y las respuestas ilegibles como {@code SRV-000} (los traduce {@code ClienteSoapHttp}).
 */
public final class AutenticacionClienteWS implements AutenticacionCliente {

    private static final String SERVICIO = "ServicioAutenticacion";

    private final ClienteSoapHttp soap;

    /** @param urlServicio URL completa del servicio, de {@code res/values/config.xml} (R9) */
    public AutenticacionClienteWS(String urlServicio) {
        this.soap = new ClienteSoapHttp(urlServicio, SERVICIO);
    }

    @Override
    public RespuestaLoginDto login(String usuario, String clave) {
        Element r = soap.enviar("login", SoapXml.parametros("usuario", usuario, "clave", clave));
        RespuestaLoginDto dto = new RespuestaLoginDto();
        SoapXml.llenarBase(dto, r);
        dto.setCodigoEmpleado(SoapXml.texto(r, "codigoEmpleado"));
        dto.setPaterno(SoapXml.texto(r, "paterno"));
        dto.setMaterno(SoapXml.texto(r, "materno"));
        dto.setNombre(SoapXml.texto(r, "nombre"));
        dto.setCiudad(SoapXml.texto(r, "ciudad"));
        dto.setDireccion(SoapXml.texto(r, "direccion"));
        dto.setUsuario(SoapXml.texto(r, "usuario"));
        return dto;
    }
}
