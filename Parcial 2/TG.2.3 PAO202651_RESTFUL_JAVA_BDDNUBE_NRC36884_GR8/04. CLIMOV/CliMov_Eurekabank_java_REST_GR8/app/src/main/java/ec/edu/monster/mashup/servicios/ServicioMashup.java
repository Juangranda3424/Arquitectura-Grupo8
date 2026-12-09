package ec.edu.monster.mashup.servicios;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.api.CodigosMashup;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.SesionMashup;

/**
 * Base de los servicios del Mashup: guarda la {@link SesionMashup} y entrega las credenciales de cada operación. Sin
 * sesión (por ejemplo, si el sistema cerró el proceso) responde como el servidor ante credenciales inválidas, para que
 * las pantallas vuelvan al acceso por el mismo camino.
 */
public abstract class ServicioMashup {

    protected final SesionMashup sesion;

    protected ServicioMashup(SesionMashup sesion) {
        this.sesion = sesion;
    }

    /** Credenciales de la sesión activa. */
    protected AccesoMashup acceso() {
        AccesoMashup acceso = sesion.acceso();
        if (acceso == null) {
            throw new ExcepcionServicio(CodigosMashup.AUTH_001, CodigosMashup.MENSAJE_SESION_NO_VALIDA);
        }
        return acceso;
    }

    /** Texto de pantalla recortado; un valor nulo se trata como vacío. */
    protected static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
