package ec.edu.monster.dto;

/**
 * Respuesta de {@code realizarDeposito}. Los campos solo tienen valor si hubo éxito.
 */
public class RespuestaDepositoDto extends RespuestaBaseDto {

    protected String codigoCuenta;
    protected String importe;
    protected String saldoAnterior;
    protected String saldoNuevo;
    protected String numeroMovimiento;

    public String getCodigoCuenta() { return codigoCuenta; }
    public String getImporte() { return importe; }
    public String getSaldoAnterior() { return saldoAnterior; }
    public String getSaldoNuevo() { return saldoNuevo; }
    public String getNumeroMovimiento() { return numeroMovimiento; }

    public void setCodigoCuenta(String codigoCuenta) { this.codigoCuenta = codigoCuenta; }
    public void setImporte(String importe) { this.importe = importe; }
    public void setSaldoAnterior(String saldoAnterior) { this.saldoAnterior = saldoAnterior; }
    public void setSaldoNuevo(String saldoNuevo) { this.saldoNuevo = saldoNuevo; }
    public void setNumeroMovimiento(String numeroMovimiento) { this.numeroMovimiento = numeroMovimiento; }
}
