package ec.edu.monster.mashup.controlador;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.api.CodigosMashup;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Conversión monetaria (conversion.jsp del Mashup web): convierte el saldo de una cuenta propia o un importe cualquiera
 * entre dos monedas. Es solo una consulta, nunca cambia saldos; la tasa la obtiene el servidor de un servicio externo
 * (Frankfurter). Si ese servicio falla al convertir el saldo de una cuenta, el saldo se muestra igual con el error.
 */
public class ConversionMashupControlador extends ControladorMashup<DatosConversionMashup> {

    /** Monedas que ofrece la pantalla, las mismas del Mashup web. */
    public static final List<String> MONEDAS = Collections.unmodifiableList(
            Arrays.asList("USD", "EUR", "GBP", "JPY", "CHF", "CAD", "MXN", "COP", "PEN", "BRL", "CNY"));

    private final BancaMashupServicio servicio;

    public ConversionMashupControlador(BancaMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, DatosConversionMashup.vacio());
        this.servicio = servicio;
    }

    /** Carga las cuentas al abrir la pantalla; no se repite al rotar. */
    public void abrir() {
        if (actual().cargado) {
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, servicio::cuentas,
                cuentas -> libreCon(new DatosConversionMashup(true, cuentas, null, null)));
    }

    /** Convierte el saldo de una de las cuentas ya cargadas. */
    public void convertirCuenta(String idCuenta, String destino) {
        DatosConversionMashup previo = actual();
        CuentaResumen cuenta = buscar(previo.cuentas, idCuenta);
        if (cuenta == null) {
            rechazar(TextosMashup.CUENTA_NO_EXISTE);
            return;
        }
        ejecutar(TextosMashup.CONSULTANDO, () -> {
            try {
                return new Resultado(servicio.convertirCuenta(idCuenta, destino), null);
            } catch (ExcepcionServicio e) {
                if (CodigosMashup.esSesionNoValida(e) || CodigosMashup.esSinPermiso(e)) {
                    throw e;
                }
                // El saldo de la cuenta se muestra aunque la consulta de la tasa falle
                return new Resultado(null, e.getMessage());
            }
        }, r -> {
            DatosConversionMashup datos = new DatosConversionMashup(true, previo.cuentas, cuenta, r.conversion);
            return r.error == null ? libreCon(datos) : falloCon(datos, r.error);
        });
    }

    /** Convierte un importe entre dos monedas. */
    public void convertirImporte(String importe, String origen, String destino) {
        DatosConversionMashup previo = actual();
        ejecutar(TextosMashup.CONSULTANDO, () -> servicio.convertirImporte(importe, origen, destino),
                conversion -> libreCon(new DatosConversionMashup(true, previo.cuentas, null, conversion)));
    }

    @Override
    protected DatosConversionMashup alFallar(DatosConversionMashup valor) {
        return valor.sinConversion();
    }

    private static CuentaResumen buscar(List<CuentaResumen> cuentas, String id) {
        for (CuentaResumen c : cuentas) {
            if (String.valueOf(c.getId()).equals(id)) {
                return c;
            }
        }
        return null;
    }

    /** Resultado de convertir el saldo de una cuenta: la conversión o el mensaje de por qué no se obtuvo. */
    private static final class Resultado {
        final Conversion conversion;
        final String error;

        Resultado(Conversion conversion, String error) {
            this.conversion = conversion;
            this.error = error;
        }
    }
}
