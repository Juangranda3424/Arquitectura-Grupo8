package ec.edu.monster.dto;

/**
 * Respuesta de {@code login}: datos del empleado (nunca su clave). Los campos solo tienen valor si hubo éxito.
 */
public class RespuestaLoginDto extends RespuestaBaseDto {

    protected String codigoEmpleado;
    protected String paterno;
    protected String materno;
    protected String nombre;
    protected String ciudad;
    protected String direccion;
    protected String usuario;

    public String getCodigoEmpleado() { return codigoEmpleado; }
    public String getPaterno() { return paterno; }
    public String getMaterno() { return materno; }
    public String getNombre() { return nombre; }
    public String getCiudad() { return ciudad; }
    public String getDireccion() { return direccion; }
    public String getUsuario() { return usuario; }

    public void setCodigoEmpleado(String codigoEmpleado) { this.codigoEmpleado = codigoEmpleado; }
    public void setPaterno(String paterno) { this.paterno = paterno; }
    public void setMaterno(String materno) { this.materno = materno; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
}
