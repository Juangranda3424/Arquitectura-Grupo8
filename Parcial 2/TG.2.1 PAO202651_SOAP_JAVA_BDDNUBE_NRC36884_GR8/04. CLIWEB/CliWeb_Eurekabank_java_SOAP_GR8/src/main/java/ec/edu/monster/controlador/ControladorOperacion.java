package ec.edu.monster.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.vista.Textos;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Molde de las pantallas que cambian saldos (depósito, retiro y transferencia), con las reglas comunes de
 * ARQUITECTURA_CLIENTE.md §4.6 para la web:
 * <ul>
 *   <li>{@code GET}: muestra la pantalla con el resultado (o el error y lo escrito) que dejó el {@code POST} anterior, una sola vez.</li>
 *   <li>{@code POST}: valida, llama al servicio, guarda el resultado y <b>redirige</b> al {@code GET} (Post/Redirect/Get): recargar
 *       la página no repite la operación. Un envío repetido de la misma sesión mientras el anterior sigue en curso se descarta.</li>
 *   <li>Errores: el mensaje, nunca el código; {@code AUTH-001} cierra la sesión y vuelve al login; cualquier otra excepción
 *       muestra el mensaje genérico, sin traza.</li>
 * </ul>
 * Las subclases validan los campos vacíos, llaman al servicio y dejan en {@code flash} lo que la pantalla mostrará.
 */
abstract class ControladorOperacion extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ControladorOperacion.class.getName());

    /** Nombre de la vista (sin ruta ni extensión) que muestra esta pantalla. */
    abstract String vista();

    /** Deja en la petición los datos fijos de la pantalla (título, botón, ruta). */
    abstract void preparar(HttpServletRequest peticion);

    /**
     * Valida y ejecuta. Si falta un campo, deja en {@code flash} el mensaje de campo obligatorio, el campo marcado y lo escrito,
     * y no llama al servicio. Los errores del servicio los lanza el servicio como {@link ExcepcionServicio}.
     */
    abstract void ejecutar(HttpServletRequest peticion, ContextoEmpleado contexto, Map<String, Object> flash);

    @Override
    protected final void doGet(HttpServletRequest peticion, HttpServletResponse respuesta)
            throws ServletException, IOException {
        ContextoWeb.cargarFlash(peticion);
        preparar(peticion);
        ContextoWeb.mostrar(peticion, respuesta, vista());
    }

    @Override
    protected final void doPost(HttpServletRequest peticion, HttpServletResponse respuesta) throws IOException {
        ContextoEmpleado contexto = ContextoWeb.contexto(peticion);
        if (!contexto.iniciarOperacion()) {
            ContextoWeb.redirigir(peticion, respuesta, peticion.getServletPath());   // envío repetido: se descarta
            return;
        }
        Map<String, Object> flash = new HashMap<>();
        try {
            ejecutar(peticion, contexto, flash);
        } catch (ExcepcionServicio e) {
            if (ContextoWeb.AUTH_001.equals(e.getCodigo())) {
                ContextoWeb.sesionNoValida(peticion, respuesta);
                return;
            }
            flash.put("error", e.getMessage());
            conservarLoEscrito(peticion, flash);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Error inesperado en " + peticion.getServletPath(), e);
            flash.put("error", Textos.ERROR_INESPERADO);
            conservarLoEscrito(peticion, flash);
        } finally {
            contexto.terminarOperacion();
        }
        ContextoWeb.guardarFlash(peticion, flash);
        ContextoWeb.redirigir(peticion, respuesta, peticion.getServletPath());
    }

    /** Ante un error se devuelven los valores escritos (nunca una clave: estas pantallas no tienen). */
    abstract void conservarLoEscrito(HttpServletRequest peticion, Map<String, Object> flash);

    static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
