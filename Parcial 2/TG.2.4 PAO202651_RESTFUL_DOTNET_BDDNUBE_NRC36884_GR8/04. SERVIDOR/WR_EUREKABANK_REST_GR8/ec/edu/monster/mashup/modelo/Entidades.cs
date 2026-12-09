namespace ec.edu.monster.mashup.modelo;

/// <summary>Fila de mash_clientes.</summary>
public class Cliente
{
    public long IdCliente { get; set; }
    public string Identificacion { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Apellido { get; set; } = "";
    public string Correo { get; set; } = "";
    public string? Telefono { get; set; }
    public string NombreCompleto => Nombre + " " + Apellido;
}

/// <summary>Fila de mash_usuarios.</summary>
public class Usuario
{
    public long IdUsuario { get; set; }
    public long IdCliente { get; set; }
    public Cliente? Cliente { get; set; }
    public string Username { get; set; } = "";
    public string PasswordHash { get; set; } = "";
    public string Rol { get; set; } = "";
    public bool Activo { get; set; }
}

/// <summary>Fila de mash_cuentas.</summary>
public class Cuenta
{
    public const string Activa = "ACTIVA";

    public long IdCuenta { get; set; }
    public long IdCliente { get; set; }
    public Cliente? Cliente { get; set; }
    public string NumeroCuenta { get; set; } = "";
    public string Tipo { get; set; } = "";
    public decimal Saldo { get; set; }
    public string Moneda { get; set; } = "";
    public string Estado { get; set; } = "";
}

/// <summary>Fila de mash_movimientos.</summary>
public class Movimiento
{
    public long IdMovimiento { get; set; }
    public long IdCuenta { get; set; }
    public string Tipo { get; set; } = "";
    public decimal Valor { get; set; }
    public DateTime Fecha { get; set; }
    public string? Descripcion { get; set; }
    public decimal SaldoResultante { get; set; }
}

/// <summary>Fila de mash_establecimientos.</summary>
public class Establecimiento
{
    public const string Activo = "ACTIVO";

    public long IdEstablecimiento { get; set; }
    public string Nombre { get; set; } = "";
    public string Ruc { get; set; } = "";
    public string? Direccion { get; set; }
    public string? Telefono { get; set; }
    public string? Correo { get; set; }
    public long IdCuentaReceptora { get; set; }
    public Cuenta? CuentaReceptora { get; set; }
    public string Estado { get; set; } = "";
    public DateTime? FechaRegistro { get; set; }
}

/// <summary>Fila de mash_codigos_qr.</summary>
public class CodigoQR
{
    public const string Activo = "ACTIVO";

    public long IdQR { get; set; }
    public long IdEstablecimiento { get; set; }
    public Establecimiento? Establecimiento { get; set; }
    public string Token { get; set; } = "";
    public string Estado { get; set; } = "";
    public DateTime? FechaCreacion { get; set; }
    public DateTime? FechaExpiracion { get; set; }
}

/// <summary>Fila de mash_pagos.</summary>
public class Pago
{
    public const string Confirmado = "CONFIRMADO";

    public long IdPago { get; set; }
    public string Referencia { get; set; } = "";
    public long IdCliente { get; set; }
    public Cliente? Cliente { get; set; }
    public long IdCuentaOrigen { get; set; }
    public Cuenta? CuentaOrigen { get; set; }
    public long IdEstablecimiento { get; set; }
    public Establecimiento? Establecimiento { get; set; }
    public long IdQR { get; set; }
    public decimal Importe { get; set; }
    public string Moneda { get; set; } = "";
    public string Estado { get; set; } = "";
    public string ClaveIdempotencia { get; set; } = "";
    public DateTime? FechaPago { get; set; }
    public DateTime? FechaCreacion { get; set; }
}

/// <summary>Fila de mash_agencias.</summary>
public class Agencia
{
    public const string Activa = "ACTIVA";

    public long IdAgencia { get; set; }
    public string Codigo { get; set; } = "";
    public string Nombre { get; set; } = "";
    public string Direccion { get; set; } = "";
    public string Ciudad { get; set; } = "";
    public string Provincia { get; set; } = "";
    public string? Telefono { get; set; }
    public string? Horario { get; set; }
    public string? Servicios { get; set; }
    public decimal Latitud { get; set; }
    public decimal Longitud { get; set; }
    public string Estado { get; set; } = "";
}
