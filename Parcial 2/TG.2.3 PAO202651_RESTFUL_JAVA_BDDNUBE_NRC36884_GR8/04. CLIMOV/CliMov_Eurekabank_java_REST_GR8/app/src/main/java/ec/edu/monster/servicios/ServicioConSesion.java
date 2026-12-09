package ec.edu.monster.servicios;

import ec.edu.monster.modelo.Sesion;

/**
 * Base de los servicios de EurekaBank: además de verificar la envoltura ({@link ServicioBase}), guardan la
 * {@link Sesion} del empleado y ofrecen la preparación de los datos de pantalla que es común a todos
 * (recorte de espacios y separador decimal).
 */
public abstract class ServicioConSesion extends ServicioBase {

    protected final Sesion sesion;

    protected ServicioConSesion(Sesion sesion) {
        this.sesion = sesion;
    }

    /**
     * El servidor valida al empleado en cada operación, así que sin sesión no se puede llamar. Si ocurre es un
     * error de programación (el controlador no debe llegar aquí sin sesión), no un error del usuario.
     */
    protected void exigirSesion() {
        if (!sesion.estaActiva()) {
            throw new IllegalStateException("No hay una sesión iniciada");
        }
    }

    /** Texto de pantalla recortado; un valor nulo se trata como vacío. */
    protected static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /** Importe recortado y con punto decimal: el servidor rechaza la coma. */
    protected static String importe(String valor) {
        return texto(valor).replace(',', '.');
    }
}
