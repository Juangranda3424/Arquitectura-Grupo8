package ec.edu.monster.vista;

import java.util.List;

/**
 * Formularios y resultados de depósito, retiro y transferencia. Solo captura y dibuja: no valida ni decide.
 * Recibe y devuelve texto; los resultados llegan ya formateados por el controlador y se muestran como una ficha de
 * recuadro verde con las etiquetas alineadas (identidad S8).
 */
public class CuentaVista extends VistaBase {

    public String pedirCodigoCuenta() {
        return pedir(Textos.CODIGO_CUENTA);
    }

    public String pedirCuentaOrigen() {
        return pedir(Textos.CUENTA_ORIGEN);
    }

    public String pedirCuentaDestino() {
        return pedir(Textos.CUENTA_DESTINO);
    }

    public String pedirImporte() {
        return pedir(Textos.IMPORTE);
    }

    /** Mensaje de éxito seguido de las líneas del resultado (cada una puede traer su propia sangría). */
    public void mostrarResultado(String mensaje, List<String> lineas) {
        Consola.ficha(Consola.simbolo("✔", "[OK]") + " " + mensaje, lineas);
    }
}
