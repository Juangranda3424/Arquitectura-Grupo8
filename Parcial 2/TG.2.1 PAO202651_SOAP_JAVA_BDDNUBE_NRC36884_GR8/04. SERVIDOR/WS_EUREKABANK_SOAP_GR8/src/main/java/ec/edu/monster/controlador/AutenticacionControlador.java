package ec.edu.monster.controlador;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.servicios.AutenticacionServicio;
import jakarta.inject.Inject;

/**
 * Valida la forma de las entradas del login y delega en el servicio.
 */
public class AutenticacionControlador extends ControladorBase {

    private final AutenticacionServicio autenticacionServicio;

    @Inject
    public AutenticacionControlador(AutenticacionServicio autenticacionServicio) {
        this.autenticacionServicio = autenticacionServicio;
    }

    public Resultado<Empleado> login(String usuario, String clave) {
        return ejecutar(() -> {
            String usuarioValido = ValidadorForma.textoHasta(usuario, "usuario",
                    Empleado.LONGITUD_MAXIMA_USUARIO);
            String claveValida = ValidadorForma.textoHasta(clave, "clave",
                    Empleado.LONGITUD_MAXIMA_CLAVE);
            return autenticacionServicio.login(usuarioValido, claveValida);
        });
    }
}
