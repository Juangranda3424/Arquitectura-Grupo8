namespace ec.edu.monster.mashup.modelo;

/// <summary>Usuario autenticado en la petición en curso.</summary>
public record UsuarioSesion(long ClienteId, string Nombre, string Rol)
{
    public const string RolAdmin = "ADMIN";
    public const string RolCliente = "CLIENTE";
}

/// <summary>Credenciales de una petición y la dirección desde la que llega.</summary>
public record Acceso(string Usuario, string Clave, string Origen);

/// <summary>Tipos de movimiento; el nombre es el valor que se guarda en la base.</summary>
public static class TipoMovimiento
{
    public const string Deposito = "DEPOSITO";
    public const string Retiro = "RETIRO";
    public const string PagoQrSalida = "PAGO_QR_SALIDA";
    public const string PagoQrEntrada = "PAGO_QR_ENTRADA";

    public static bool EsSalida(string tipo) => tipo is Retiro or PagoQrSalida;
}

/// <summary>Efecto de un depósito o un retiro.</summary>
public record ResultadoOperacion(string Tipo, decimal Valor, decimal SaldoAnterior, decimal SaldoNuevo,
    string NumeroCuenta, string Moneda);

/// <summary>Equivalente informativo de un importe en otra moneda.</summary>
public record Conversion(decimal Importe, string Origen, string Destino, decimal Tasa, DateOnly? Fecha,
    decimal Resultado);

/// <summary>Datos que envía el administrador para registrar un comercio.</summary>
public record SolicitudComercio(string? Nombre, string? Ruc, string? Direccion, string? Telefono, string? Correo);

/// <summary>Comercio con su cuenta receptora y, si tiene, su código vigente.</summary>
public record ComercioResumen(long Id, string Nombre, string Ruc, string NumeroCuenta, string Estado, long? IdQR,
    string? Token);
