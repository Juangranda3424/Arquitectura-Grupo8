package ec.edu.monster.mashup.controlador;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.modelo.TokenQr;

/**
 * Pantalla de lectura del código QR (pago-qr.jsp del Mashup web): la cámara, una imagen o el código escrito a mano. Leer
 * un código nunca paga: solo se comprueba su forma y se pasa a la confirmación, que identifica al comercio en el servidor.
 * Muestra el mensaje de error de un código inválido o el que devuelve la confirmación cuando el servidor lo rechaza.
 */
public class PagoQrMashupControlador extends ViewModel {

    private final SesionMashup sesion;
    private final MutableLiveData<String> mensaje = new MutableLiveData<>();

    public PagoQrMashupControlador(SesionMashup sesion) {
        this.sesion = sesion;
    }

    /** Sin sesión (p. ej. el sistema cerró el proceso) la pantalla no tiene sentido: la actividad vuelve al acceso. */
    public boolean haySesion() {
        return sesion.estaActiva();
    }

    /** El error que se muestra bajo el encabezado, o {@code null} si no hay. */
    public LiveData<String> getMensaje() {
        return mensaje;
    }

    /**
     * Comprueba el texto leído (el contenido completo del QR o solo su token).
     *
     * @return el token normalizado para abrir la confirmación, o {@code null} si el código no es válido (se muestra el error)
     */
    public String leer(String texto) {
        String token = TokenQr.leer(texto);
        mensaje.setValue(token == null ? TokenQr.TOKEN_INVALIDO : null);
        return token;
    }

    /** Muestra el motivo por el que la confirmación no pudo identificar el comercio (QR inactivo, expirado, inexistente...). */
    public void rechazado(String motivo) {
        mensaje.setValue(motivo);
    }

    public void limpiar() {
        mensaje.setValue(null);
    }
}
