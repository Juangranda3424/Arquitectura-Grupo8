namespace ec.edu.monster.mashup.modelo;

public record AgenciaDto(string Id, string Codigo, string Nombre, string Direccion, string Ciudad, string Provincia,
    string? Telefono, string? Horario, string? Servicios, string Latitud, string Longitud);
