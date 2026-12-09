package ec.edu.monster.ws.contrato;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Respuesta de login: datos del empleado (nunca su clave). Los campos solo existen si hubo éxito.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RespuestaLogin", propOrder = {"codigoEmpleado", "paterno", "materno", "nombre",
        "ciudad", "direccion", "usuario"})
public class RespuestaLogin extends RespuestaBase {

    private String codigoEmpleado;
    private String paterno;
    private String materno;
    private String nombre;
    private String ciudad;
    private String direccion;
    private String usuario;

    public RespuestaLogin() {
    }

    public void cargarDatos(String codigoEmpleado, String paterno, String materno, String nombre,
            String ciudad, String direccion, String usuario) {
        this.codigoEmpleado = codigoEmpleado;
        this.paterno = paterno;
        this.materno = materno;
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.direccion = direccion;
        this.usuario = usuario;
    }

    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public String getPaterno() {
        return paterno;
    }

    public String getMaterno() {
        return materno;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCiudad() {
        return ciudad;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getUsuario() {
        return usuario;
    }
}
