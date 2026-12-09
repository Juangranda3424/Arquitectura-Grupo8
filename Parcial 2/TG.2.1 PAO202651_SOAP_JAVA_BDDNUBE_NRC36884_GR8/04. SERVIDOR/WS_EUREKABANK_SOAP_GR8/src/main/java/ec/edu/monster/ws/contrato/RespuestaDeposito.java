package ec.edu.monster.ws.contrato;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Respuesta de un depósito. Los campos propios solo existen si hubo éxito.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RespuestaDeposito", propOrder = {"codigoCuenta", "importe", "saldoAnterior",
        "saldoNuevo", "numeroMovimiento"})
public class RespuestaDeposito extends RespuestaBase {

    private String codigoCuenta;
    private String importe;
    private String saldoAnterior;
    private String saldoNuevo;
    private String numeroMovimiento;

    public RespuestaDeposito() {
    }

    public void cargarDatos(String codigoCuenta, String importe, String saldoAnterior,
            String saldoNuevo, String numeroMovimiento) {
        this.codigoCuenta = codigoCuenta;
        this.importe = importe;
        this.saldoAnterior = saldoAnterior;
        this.saldoNuevo = saldoNuevo;
        this.numeroMovimiento = numeroMovimiento;
    }

    public String getCodigoCuenta() {
        return codigoCuenta;
    }

    public String getImporte() {
        return importe;
    }

    public String getSaldoAnterior() {
        return saldoAnterior;
    }

    public String getSaldoNuevo() {
        return saldoNuevo;
    }

    public String getNumeroMovimiento() {
        return numeroMovimiento;
    }
}
