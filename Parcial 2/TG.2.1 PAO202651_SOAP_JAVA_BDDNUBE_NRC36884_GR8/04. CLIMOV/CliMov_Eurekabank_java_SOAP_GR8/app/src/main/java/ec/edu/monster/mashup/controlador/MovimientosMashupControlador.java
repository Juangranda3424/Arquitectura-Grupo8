package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.SesionMashup;
import ec.edu.monster.mashup.servicios.BancaMashupServicio;
import ec.edu.monster.mashup.vista.TextosMashup;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Movimientos de una cuenta y registro de depósitos y retiros (movimientos.jsp del Mashup web). Consultar muestra la
 * cuenta elegida (o la primera) con su saldo e historial; registrar una operación la ejecuta, actualiza saldo e historial
 * y deja la tarjeta de resultado. Si algo falla se conserva la consulta y se descarta la tarjeta anterior.
 */
public class MovimientosMashupControlador extends ControladorMashup<DatosMovimientosMashup> {

    private final BancaMashupServicio servicio;

    public MovimientosMashupControlador(BancaMashupServicio servicio, SesionMashup sesion, Executor ejecutor) {
        super(ejecutor, sesion, DatosMovimientosMashup.vacio());
        this.servicio = servicio;
    }

    /**
     * Primera consulta al abrir la pantalla: la cuenta pedida o, sin ella, la primera del cliente. No se repite al rotar
     * la pantalla.
     */
    public void abrir(String cuentaPedida) {
        if (actual().cargado) {
            return;
        }
        consultar(cuentaPedida);
    }

    /** Muestra la cuenta indicada con su saldo e historial ({@code null}: la primera). */
    public void consultar(String idCuenta) {
        ejecutar(TextosMashup.CONSULTANDO, () -> cargar(idCuenta, null), datos -> datos.cuentaInexistente
                ? falloCon(datos.datos, TextosMashup.CUENTA_NO_EXISTE) : libreCon(datos.datos));
    }

    /** Registra un depósito o un retiro en la cuenta seleccionada. */
    public void registrar(boolean deposito, String valor) {
        CuentaResumen cuenta = actual().seleccionada;
        if (cuenta == null) {
            rechazar(TextosMashup.CUENTA_NO_EXISTE);
            return;
        }
        String id = String.valueOf(cuenta.getId());
        ejecutar(TextosMashup.PROCESANDO, () -> {
            ResultadoOperacion resultado = deposito ? servicio.depositar(id, valor) : servicio.retirar(id, valor);
            return cargar(id, resultado);
        }, datos -> libreCon(datos.datos));
    }

    @Override
    protected DatosMovimientosMashup alFallar(DatosMovimientosMashup valor) {
        return valor.sinResultado();
    }

    /** Cuentas, cuenta elegida e historial; todo junto, para publicarlo de una vez. */
    private Carga cargar(String idPedida, ResultadoOperacion resultado) {
        List<CuentaResumen> cuentas = servicio.cuentas();
        CuentaResumen elegida = elegir(cuentas, idPedida);
        boolean inexistente = idPedida != null && elegida == null;
        List<MovimientoDetalle> movimientos = elegida == null
                ? Collections.<MovimientoDetalle>emptyList()
                : servicio.movimientos(String.valueOf(elegida.getId()));
        return new Carga(new DatosMovimientosMashup(true, cuentas, elegida, movimientos, resultado), inexistente);
    }

    private static CuentaResumen elegir(List<CuentaResumen> cuentas, String idPedida) {
        for (CuentaResumen c : cuentas) {
            if (idPedida == null || String.valueOf(c.getId()).equals(idPedida.trim())) {
                return c;
            }
        }
        return null;
    }

    /** Resultado de la carga: los datos y si la cuenta pedida no existe (se muestra el error con las cuentas). */
    private static final class Carga {
        final DatosMovimientosMashup datos;
        final boolean cuentaInexistente;

        Carga(DatosMovimientosMashup datos, boolean cuentaInexistente) {
            this.datos = datos;
            this.cuentaInexistente = cuentaInexistente;
        }
    }
}
