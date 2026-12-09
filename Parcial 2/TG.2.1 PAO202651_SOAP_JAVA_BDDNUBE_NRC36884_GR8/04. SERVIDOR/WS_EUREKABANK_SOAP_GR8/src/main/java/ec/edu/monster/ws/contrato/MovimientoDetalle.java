package ec.edu.monster.ws.contrato;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Un movimiento dentro de la lista de {@link RespuestaMovimientos}. Todo viaja como texto.
 * La cuenta de referencia es opcional: solo existe en las transferencias.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MovimientoDetalle", propOrder = {"codigoCuenta", "numeroMovimiento", "fecha",
        "tipoMovimiento", "accion", "importe", "empleadoNombre", "cuentaReferencia"})
public class MovimientoDetalle {

    private String codigoCuenta;
    private String numeroMovimiento;
    private String fecha;
    private String tipoMovimiento;
    private String accion;
    private String importe;
    private String empleadoNombre;
    private String cuentaReferencia;

    public MovimientoDetalle() {
    }

    public MovimientoDetalle(String codigoCuenta, String numeroMovimiento, String fecha,
            String tipoMovimiento, String accion, String importe, String empleadoNombre,
            String cuentaReferencia) {
        this.codigoCuenta = codigoCuenta;
        this.numeroMovimiento = numeroMovimiento;
        this.fecha = fecha;
        this.tipoMovimiento = tipoMovimiento;
        this.accion = accion;
        this.importe = importe;
        this.empleadoNombre = empleadoNombre;
        this.cuentaReferencia = cuentaReferencia;
    }

    public String getCodigoCuenta() {
        return codigoCuenta;
    }

    public String getNumeroMovimiento() {
        return numeroMovimiento;
    }

    public String getFecha() {
        return fecha;
    }

    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public String getAccion() {
        return accion;
    }

    public String getImporte() {
        return importe;
    }

    public String getEmpleadoNombre() {
        return empleadoNombre;
    }

    public String getCuentaReferencia() {
        return cuentaReferencia;
    }
}
