package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.DatosComercio;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.servicios.PagosMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Supplier;

/**
 * Confirmación del pago con QR (confirmar-pago.jsp del Mashup web). Al abrir identifica al comercio del código y trae las
 * cuentas activas del cliente; no paga nada. Al confirmar paga con la clave de idempotencia de esta solicitud, generada una
 * sola vez al abrir y conservada mientras la pantalla viva: reintentar el envío (doble toque, error de red) no puede cobrar dos
 * veces, y si el servidor rechaza el pago se conserva todo para corregir el importe o la cuenta.
 */
public class ConfirmarPagoMashupControlador extends ControladorMashup<DatosConfirmacionPago> {

    private final PagosMashupServicio pagos;
    private final BancaMashupServicio banca;
    private final Supplier<String> generadorClave;

    /** @param generadorClave entrega una clave única por solicitud (en producción, un UUID aleatorio) */
    public ConfirmarPagoMashupControlador(PagosMashupServicio pagos, BancaMashupServicio banca, SesionMashup sesion,
            Supplier<String> generadorClave, Executor ejecutor) {
        super(ejecutor, sesion, DatosConfirmacionPago.vacio());
        this.pagos = pagos;
        this.banca = banca;
        this.generadorClave = generadorClave;
    }

    /**
     * Identifica el comercio del código y carga las cuentas activas. No se repite al rotar la pantalla. Si el servidor rechaza
     * el código (inactivo, expirado, inexistente, comercio inactivo) queda el error y la pantalla no se marca como cargada.
     */
    public void abrir(String token) {
        if (actual().cargado) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, () -> {
            DatosComercio comercio = pagos.identificarComercio(token);
            List<CuentaResumen> activas = new ArrayList<>();
            for (CuentaResumen cuenta : banca.cuentas()) {
                if (cuenta.isActiva()) {
                    activas.add(cuenta);
                }
            }
            return new DatosConfirmacionPago(true, token, comercio, activas, generadorClave.get(), null);
        }, this::libreCon);
    }

    /** Confirma el pago desde la cuenta indicada. Sin cuentas no se llama al servidor; el importe lo valida el servidor. */
    public void pagar(String idCuenta, String importe) {
        DatosConfirmacionPago datos = actual();
        if (!datos.cargado || datos.cuentas.isEmpty() || idCuenta == null) {
            rechazar(TextosMashup.SIN_CUENTAS_ACTIVAS);
            return;
        }
        ejecutar(TextosMashup.PROCESANDO, () -> pagos.pagar(idCuenta, datos.token, importe, datos.clave),
                referencia -> libreCon(datos.pagado(referencia)));
    }
}
