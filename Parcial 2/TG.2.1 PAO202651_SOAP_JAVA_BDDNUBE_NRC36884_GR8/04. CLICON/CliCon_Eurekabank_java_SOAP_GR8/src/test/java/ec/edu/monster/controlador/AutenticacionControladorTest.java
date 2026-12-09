package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.vista.AutenticacionVista;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AutenticacionControladorTest {

    private final List<String> pantalla = new ArrayList<>();
    private final List<String> llamadas = new ArrayList<>();
    private String usuarioIngresado = "cromero";
    private String claveIngresada = "chicho";

    private final AutenticacionVista vista = new AutenticacionVista() {
        @Override public int elegirInicio() { return 0; }
        @Override public void mostrarFormulario() { }
        @Override public String pedirUsuario() { return usuarioIngresado; }
        @Override public String pedirClave() { return claveIngresada; }
        @Override public void mostrar(String mensaje) { pantalla.add(mensaje); }
        @Override public void mostrarError(String mensaje) { pantalla.add("error:" + mensaje); }
    };

    private final AutenticacionServicio servicio = new AutenticacionServicio(null, new Sesion()) {
        @Override public RespuestaLoginDto iniciarSesion(String usuario, String clave) {
            llamadas.add("iniciarSesion(" + usuario + "," + clave + ")");
            RespuestaLoginDto r = new RespuestaLoginDto();
            r.setNombre("Carlos Alberto");
            r.setPaterno("Romero");
            return r;
        }
    };

    private final AutenticacionControlador controlador = new AutenticacionControlador(vista, servicio);

    @Test
    void conCredencialesCompletasIniciaSesion() {
        Resultado resultado = controlador.iniciar();

        assertEquals(Resultado.SESION_INICIADA, resultado);
        assertEquals(List.of("iniciarSesion(cromero,chicho)"), llamadas);
    }

    @Test
    void sinUsuarioMuestraCampoObligatorioYNoLlamaAlServicio() {
        usuarioIngresado = "";

        Resultado resultado = controlador.iniciar();

        assertEquals(Resultado.SESION_NO_INICIADA, resultado);
        assertTrue(llamadas.isEmpty());
        assertTrue(pantalla.contains("error:El campo usuario es obligatorio"));
    }
}
