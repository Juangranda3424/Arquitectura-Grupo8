package ec.edu.monster.mashup.servicios;

import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.PerfilCliente;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.SesionMashup;

import java.util.List;
import java.util.Locale;

/**
 * Banca del Mashup: perfil, cuentas, movimientos, depósitos, retiros y conversión de monedas. Cada operación lleva las
 * credenciales de la sesión; las reglas (propiedad de la cuenta, saldo, formato del valor) las aplica el servidor y sus
 * mensajes llegan tal cual.
 */
public class BancaMashupServicio extends ServicioMashup {

    private final ClienteMashup cliente;

    public BancaMashupServicio(ClienteMashup cliente, SesionMashup sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    public PerfilCliente perfil() {
        return cliente.perfil(acceso());
    }

    public List<CuentaResumen> cuentas() {
        return cliente.cuentas(acceso());
    }

    public List<MovimientoDetalle> movimientos(String idCuenta) {
        return cliente.movimientos(acceso(), texto(idCuenta));
    }

    public ResultadoOperacion depositar(String idCuenta, String valor) {
        return cliente.depositar(acceso(), texto(idCuenta), texto(valor));
    }

    public ResultadoOperacion retirar(String idCuenta, String valor) {
        return cliente.retirar(acceso(), texto(idCuenta), texto(valor));
    }

    /** Convierte el saldo de una cuenta propia a la moneda de destino (consulta informativa). */
    public Conversion convertirCuenta(String idCuenta, String destino) {
        return cliente.convertirCuenta(acceso(), texto(idCuenta), codigoMoneda(destino));
    }

    /** Convierte un importe entre dos monedas (consulta informativa). */
    public Conversion convertirImporte(String importe, String origen, String destino) {
        return cliente.convertirImporte(acceso(), texto(importe), codigoMoneda(origen), codigoMoneda(destino));
    }

    private static String codigoMoneda(String moneda) {
        return texto(moneda).toUpperCase(Locale.ROOT);
    }
}
