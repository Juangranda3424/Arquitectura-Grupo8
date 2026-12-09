package ec.edu.monster.dto;

/**
 * Respuesta de {@code realizarTransferencia}: el resultado de ambas cuentas. Los campos solo tienen valor si hubo éxito.
 */
public class RespuestaTransferenciaDto extends RespuestaBaseDto {

    protected String cuentaOrigen;
    protected String cuentaDestino;
    protected String importe;
    protected String saldoAnteriorOrigen;
    protected String saldoNuevoOrigen;
    protected String saldoAnteriorDestino;
    protected String saldoNuevoDestino;
    protected String numeroMovimientoOrigen;
    protected String numeroMovimientoDestino;

    public String getCuentaOrigen() { return cuentaOrigen; }
    public String getCuentaDestino() { return cuentaDestino; }
    public String getImporte() { return importe; }
    public String getSaldoAnteriorOrigen() { return saldoAnteriorOrigen; }
    public String getSaldoNuevoOrigen() { return saldoNuevoOrigen; }
    public String getSaldoAnteriorDestino() { return saldoAnteriorDestino; }
    public String getSaldoNuevoDestino() { return saldoNuevoDestino; }
    public String getNumeroMovimientoOrigen() { return numeroMovimientoOrigen; }
    public String getNumeroMovimientoDestino() { return numeroMovimientoDestino; }

    public void setCuentaOrigen(String cuentaOrigen) { this.cuentaOrigen = cuentaOrigen; }
    public void setCuentaDestino(String cuentaDestino) { this.cuentaDestino = cuentaDestino; }
    public void setImporte(String importe) { this.importe = importe; }
    public void setSaldoAnteriorOrigen(String saldoAnteriorOrigen) { this.saldoAnteriorOrigen = saldoAnteriorOrigen; }
    public void setSaldoNuevoOrigen(String saldoNuevoOrigen) { this.saldoNuevoOrigen = saldoNuevoOrigen; }
    public void setSaldoAnteriorDestino(String saldoAnteriorDestino) { this.saldoAnteriorDestino = saldoAnteriorDestino; }
    public void setSaldoNuevoDestino(String saldoNuevoDestino) { this.saldoNuevoDestino = saldoNuevoDestino; }
    public void setNumeroMovimientoOrigen(String numeroMovimientoOrigen) { this.numeroMovimientoOrigen = numeroMovimientoOrigen; }
    public void setNumeroMovimientoDestino(String numeroMovimientoDestino) { this.numeroMovimientoDestino = numeroMovimientoDestino; }
}
