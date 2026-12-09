package ec.edu.monster.controlador;

import ec.edu.monster.dto.OperacionCuentaRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.dto.TransferenciaRespuesta;
import ec.edu.monster.modelo.Cuenta;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.servicios.CuentaServicio;
import jakarta.inject.Inject;
import java.math.BigDecimal;

/**
 * Valida la forma de las entradas de depósito, retiro y transferencia y delega en el servicio.
 * Las entradas llegan como texto; aquí se validan y se convierten a sus tipos reales.
 */
public class CuentaControlador extends ControladorBase {

    private static final int MAX_ENTEROS_IMPORTE = 10;
    private static final int MAX_DECIMALES_IMPORTE = 2;

    private final CuentaServicio cuentaServicio;

    @Inject
    public CuentaControlador(CuentaServicio cuentaServicio) {
        this.cuentaServicio = cuentaServicio;
    }

    public Resultado<OperacionCuentaRespuesta> depositar(String codigoCuenta, String importe,
            String usuarioEmpleado, String claveEmpleado) {
        return ejecutar(() -> {
            String cuenta = codigoCuenta(codigoCuenta, "código de cuenta");
            BigDecimal monto = importe(importe);
            String usuario = usuarioEmpleado(usuarioEmpleado);
            String clave = claveEmpleado(claveEmpleado);
            return cuentaServicio.depositar(cuenta, monto, usuario, clave);
        });
    }

    public Resultado<OperacionCuentaRespuesta> retirar(String codigoCuenta, String importe,
            String usuarioEmpleado, String claveEmpleado) {
        return ejecutar(() -> {
            String cuenta = codigoCuenta(codigoCuenta, "código de cuenta");
            BigDecimal monto = importe(importe);
            String usuario = usuarioEmpleado(usuarioEmpleado);
            String clave = claveEmpleado(claveEmpleado);
            return cuentaServicio.retirar(cuenta, monto, usuario, clave);
        });
    }

    public Resultado<TransferenciaRespuesta> transferir(String cuentaOrigen, String cuentaDestino,
            String importe, String usuarioEmpleado, String claveEmpleado) {
        return ejecutar(() -> {
            String origen = codigoCuenta(cuentaOrigen, "cuenta de origen");
            String destino = codigoCuenta(cuentaDestino, "cuenta de destino");
            BigDecimal monto = importe(importe);
            String usuario = usuarioEmpleado(usuarioEmpleado);
            String clave = claveEmpleado(claveEmpleado);
            return cuentaServicio.transferir(origen, destino, monto, usuario, clave);
        });
    }

    private String codigoCuenta(String valor, String campo) {
        return ValidadorForma.digitosExactos(valor, campo, Cuenta.LONGITUD_CODIGO);
    }

    private BigDecimal importe(String valor) {
        return ValidadorForma.decimalPositivo(valor, "importe", MAX_ENTEROS_IMPORTE,
                MAX_DECIMALES_IMPORTE);
    }

    private String usuarioEmpleado(String valor) {
        return ValidadorForma.textoHasta(valor, "usuario del empleado", Empleado.LONGITUD_MAXIMA_USUARIO);
    }

    private String claveEmpleado(String valor) {
        return ValidadorForma.textoHasta(valor, "clave del empleado", Empleado.LONGITUD_MAXIMA_CLAVE);
    }
}
