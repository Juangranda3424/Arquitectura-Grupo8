package ec.edu.monster.mashup.modelo;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

/**
 * Las agencias en el JSON que espera la página del mapa (el mismo de {@code /api/agencias} del Mashup web): identificador y
 * coordenadas como números, el resto como texto, y sin los campos que no tienen valor. Se arma campo por campo, sin
 * reflexión, para no depender del nombre de los campos del modelo.
 */
public final class AgenciasJson {

    private AgenciasJson() {
    }

    public static String aJson(List<AgenciaMapa> agencias) {
        JsonArray lista = new JsonArray();
        for (AgenciaMapa a : agencias) {
            JsonObject o = new JsonObject();
            o.addProperty("id", a.getId());
            texto(o, "codigo", a.getCodigo());
            texto(o, "nombre", a.getNombre());
            texto(o, "direccion", a.getDireccion());
            texto(o, "ciudad", a.getCiudad());
            texto(o, "provincia", a.getProvincia());
            texto(o, "telefono", a.getTelefono());
            texto(o, "horario", a.getHorario());
            texto(o, "servicios", a.getServicios());
            o.addProperty("latitud", a.getLatitud());
            o.addProperty("longitud", a.getLongitud());
            lista.add(o);
        }
        return lista.toString();
    }

    private static void texto(JsonObject objeto, String campo, String valor) {
        if (valor != null) {
            objeto.addProperty(campo, valor);
        }
    }
}
