using System.Text.Json.Serialization;

namespace ec.edu.monster.api.contrato;

/// <summary>
/// Respuesta de login: datos del empleado (nunca su clave). Los campos solo existen si hubo éxito.
/// </summary>
public class RespuestaLogin : RespuestaBase
{
    [JsonPropertyName("codigoEmpleado"), JsonPropertyOrder(1)] public string? CodigoEmpleado { get; private set; }
    [JsonPropertyName("paterno"), JsonPropertyOrder(2)] public string? Paterno { get; private set; }
    [JsonPropertyName("materno"), JsonPropertyOrder(3)] public string? Materno { get; private set; }
    [JsonPropertyName("nombre"), JsonPropertyOrder(4)] public string? Nombre { get; private set; }
    [JsonPropertyName("ciudad"), JsonPropertyOrder(5)] public string? Ciudad { get; private set; }
    [JsonPropertyName("direccion"), JsonPropertyOrder(6)] public string? Direccion { get; private set; }
    [JsonPropertyName("usuario"), JsonPropertyOrder(7)] public string? Usuario { get; private set; }

    public void CargarDatos(string codigoEmpleado, string paterno, string materno, string nombre,
        string ciudad, string? direccion, string usuario)
    {
        CodigoEmpleado = codigoEmpleado;
        Paterno = paterno;
        Materno = materno;
        Nombre = nombre;
        Ciudad = ciudad;
        Direccion = direccion;
        Usuario = usuario;
    }
}
