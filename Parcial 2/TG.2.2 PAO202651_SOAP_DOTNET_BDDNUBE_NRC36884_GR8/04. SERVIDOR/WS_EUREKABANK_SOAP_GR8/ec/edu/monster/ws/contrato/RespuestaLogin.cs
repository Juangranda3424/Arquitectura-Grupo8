using System.Runtime.Serialization;

namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Respuesta de login: datos del empleado (nunca su clave). Los campos solo existen si hubo éxito.
/// </summary>
[DataContract(Name = "RespuestaLogin", Namespace = ConvencionSoap.Tns)]
public class RespuestaLogin : RespuestaBase
{
    [DataMember(Name = "codigoEmpleado", Order = 0, EmitDefaultValue = false)] public string? CodigoEmpleado { get; private set; }
    [DataMember(Name = "paterno", Order = 1, EmitDefaultValue = false)] public string? Paterno { get; private set; }
    [DataMember(Name = "materno", Order = 2, EmitDefaultValue = false)] public string? Materno { get; private set; }
    [DataMember(Name = "nombre", Order = 3, EmitDefaultValue = false)] public string? Nombre { get; private set; }
    [DataMember(Name = "ciudad", Order = 4, EmitDefaultValue = false)] public string? Ciudad { get; private set; }
    [DataMember(Name = "direccion", Order = 5, EmitDefaultValue = false)] public string? Direccion { get; private set; }
    [DataMember(Name = "usuario", Order = 6, EmitDefaultValue = false)] public string? Usuario { get; private set; }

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
