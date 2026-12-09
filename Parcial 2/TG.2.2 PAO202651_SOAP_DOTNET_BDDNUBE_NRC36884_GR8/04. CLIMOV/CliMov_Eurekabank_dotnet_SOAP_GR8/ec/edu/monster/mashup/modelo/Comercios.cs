namespace ec.edu.monster.mashup.modelo;

public record ComercioDto(string Id, string Nombre, string Ruc, string NumeroCuenta, string Estado, string? IdQR,
    string? Token)
{
    public bool Activo => Estado == "ACTIVO";
    public bool TieneQr => IdQR is not null;
    public bool PuedeGenerar => IdQR is null && Activo;
    public bool SinQr => IdQR is null && !Activo;
    public string RucTexto => "RUC " + Ruc;
    public string CuentaTexto => "Cuenta receptora " + NumeroCuenta;
}

public record QrDto(string IdQR, string Contenido, string ImagenBase64);

public record SolicitudComercio(string Nombre, string Ruc, string Direccion, string Telefono, string Correo);
