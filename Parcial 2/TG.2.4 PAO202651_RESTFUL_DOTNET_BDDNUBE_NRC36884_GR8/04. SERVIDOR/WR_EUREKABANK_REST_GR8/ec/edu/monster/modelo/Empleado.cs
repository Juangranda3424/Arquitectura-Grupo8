namespace ec.edu.monster.modelo;

/// <summary>
/// Empleado del banco (tabla empleado). Nunca lleva la clave.
/// </summary>
public record Empleado(
    string Codigo,
    string Paterno,
    string Materno,
    string Nombre,
    string Ciudad,
    string? Direccion,
    string Usuario)
{
    public const int LongitudMaximaUsuario = 15;
    public const int LongitudMaximaClave = 15;
}
