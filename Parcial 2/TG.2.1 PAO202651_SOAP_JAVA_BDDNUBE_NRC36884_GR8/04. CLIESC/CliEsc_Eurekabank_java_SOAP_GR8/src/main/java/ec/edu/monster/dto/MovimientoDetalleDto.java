package ec.edu.monster.dto;

/**
 * Un movimiento de la lista de {@link RespuestaMovimientosDto}. La cuenta de referencia es opcional
 * (solo existe en las transferencias): es {@code null} cuando no aplica.
 */
public class MovimientoDetalleDto {

    protected String codigoCuenta;
    protected String numeroMovimiento;
    protected String fecha;
    protected String tipoMovimiento;
    protected String accion;
    protected String importe;
    protected String empleadoNombre;
    protected String cuentaReferencia;

    public String getCodigoCuenta() { return codigoCuenta; }
    public String getNumeroMovimiento() { return numeroMovimiento; }
    public String getFecha() { return fecha; }
    public String getTipoMovimiento() { return tipoMovimiento; }
    public String getAccion() { return accion; }
    public String getImporte() { return importe; }
    public String getEmpleadoNombre() { return empleadoNombre; }
    public String getCuentaReferencia() { return cuentaReferencia; }

    public void setCodigoCuenta(String codigoCuenta) { this.codigoCuenta = codigoCuenta; }
    public void setNumeroMovimiento(String numeroMovimiento) { this.numeroMovimiento = numeroMovimiento; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public void setTipoMovimiento(String tipoMovimiento) { this.tipoMovimiento = tipoMovimiento; }
    public void setAccion(String accion) { this.accion = accion; }
    public void setImporte(String importe) { this.importe = importe; }
    public void setEmpleadoNombre(String empleadoNombre) { this.empleadoNombre = empleadoNombre; }
    public void setCuentaReferencia(String cuentaReferencia) { this.cuentaReferencia = cuentaReferencia; }
}
