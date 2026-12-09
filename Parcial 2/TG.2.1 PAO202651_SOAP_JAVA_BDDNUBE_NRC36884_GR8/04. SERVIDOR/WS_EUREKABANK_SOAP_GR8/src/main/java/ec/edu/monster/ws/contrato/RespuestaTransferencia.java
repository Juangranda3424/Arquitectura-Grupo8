package ec.edu.monster.ws.contrato;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Respuesta de una transferencia. Los campos propios solo existen si hubo éxito.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RespuestaTransferencia", propOrder = {"cuentaOrigen", "cuentaDestino", "importe",
        "saldoAnteriorOrigen", "saldoNuevoOrigen", "saldoAnteriorDestino", "saldoNuevoDestino",
        "numeroMovimientoOrigen", "numeroMovimientoDestino"})
public class RespuestaTransferencia extends RespuestaBase {

    private String cuentaOrigen;
    private String cuentaDestino;
    private String importe;
    private String saldoAnteriorOrigen;
    private String saldoNuevoOrigen;
    private String saldoAnteriorDestino;
    private String saldoNuevoDestino;
    private String numeroMovimientoOrigen;
    private String numeroMovimientoDestino;

    public RespuestaTransferencia() {
    }

    public void cargarDatos(String cuentaOrigen, String cuentaDestino, String importe,
            String saldoAnteriorOrigen, String saldoNuevoOrigen, String saldoAnteriorDestino,
            String saldoNuevoDestino, String numeroMovimientoOrigen, String numeroMovimientoDestino) {
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.importe = importe;
        this.saldoAnteriorOrigen = saldoAnteriorOrigen;
        this.saldoNuevoOrigen = saldoNuevoOrigen;
        this.saldoAnteriorDestino = saldoAnteriorDestino;
        this.saldoNuevoDestino = saldoNuevoDestino;
        this.numeroMovimientoOrigen = numeroMovimientoOrigen;
        this.numeroMovimientoDestino = numeroMovimientoDestino;
    }

    public String getCuentaOrigen() {
        return cuentaOrigen;
    }

    public String getCuentaDestino() {
        return cuentaDestino;
    }

    public String getImporte() {
        return importe;
    }

    public String getSaldoAnteriorOrigen() {
        return saldoAnteriorOrigen;
    }

    public String getSaldoNuevoOrigen() {
        return saldoNuevoOrigen;
    }

    public String getSaldoAnteriorDestino() {
        return saldoAnteriorDestino;
    }

    public String getSaldoNuevoDestino() {
        return saldoNuevoDestino;
    }

    public String getNumeroMovimientoOrigen() {
        return numeroMovimientoOrigen;
    }

    public String getNumeroMovimientoDestino() {
        return numeroMovimientoDestino;
    }
}
