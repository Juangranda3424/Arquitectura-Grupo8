namespace ec.edu.monster.dto;

/// <summary>
/// Respuesta de <c>login</c>: datos del empleado (nunca su clave). Los campos solo tienen valor si hubo éxito.
/// </summary>
public class RespuestaLoginDto : RespuestaBaseDto
{
    public string? CodigoEmpleado { get; set; }
    public string? Paterno { get; set; }
    public string? Materno { get; set; }
    public string? Nombre { get; set; }
    public string? Ciudad { get; set; }
    public string? Direccion { get; set; }
    public string? Usuario { get; set; }
}
