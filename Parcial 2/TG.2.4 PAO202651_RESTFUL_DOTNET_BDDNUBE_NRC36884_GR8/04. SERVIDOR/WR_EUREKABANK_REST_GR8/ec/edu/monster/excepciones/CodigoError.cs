namespace ec.edu.monster.excepciones;

/// <summary>
/// Catálogo de errores del servidor. Cada entrada define código, mensaje por defecto y categoría.
/// Un código nunca se reutiliza con otro significado.
/// Es una clase con instancias fijas y no un <c>enum</c>, porque un enum de C# no lleva datos.
/// </summary>
public sealed class CodigoError
{
    public enum CategoriaError
    {
        Validacion, NoEncontrado, Conflicto, OperacionInvalida, NoAutorizado,
        MetodoNoPermitido, TipoNoSoportado, Prohibido, ServicioExterno, Tecnico
    }

    public static readonly CodigoError DATA_001 = new("DATA-001", "Dato de entrada inválido", CategoriaError.Validacion);

    public static readonly CodigoError AUTH_001 = new("AUTH-001", "Usuario o clave incorrectos", CategoriaError.NoAutorizado);

    public static readonly CodigoError CTA_001 = new("CTA-001", "La cuenta no existe", CategoriaError.NoEncontrado);
    public static readonly CodigoError CTA_002 = new("CTA-002", "La cuenta no está activa", CategoriaError.OperacionInvalida);
    public static readonly CodigoError CTA_004 = new("CTA-004", "Saldo insuficiente", CategoriaError.OperacionInvalida);
    public static readonly CodigoError CTA_005 = new("CTA-005", "No se puede transferir a la misma cuenta", CategoriaError.OperacionInvalida);
    public static readonly CodigoError CTA_006 = new("CTA-006", "Las cuentas deben ser de la misma moneda", CategoriaError.OperacionInvalida);
    public static readonly CodigoError CTA_007 = new("CTA-007", "La cuenta destino no existe", CategoriaError.NoEncontrado);

    // Mashup. Los MSH son genéricos: el mensaje específico viaja en la excepción.
    public static readonly CodigoError AUTH_002 = new("AUTH-002", "Demasiados intentos fallidos. Espere unos minutos e inténtelo de nuevo", CategoriaError.NoAutorizado);
    public static readonly CodigoError PERM_001 = new("PERM-001", "No tiene permiso para esta operación", CategoriaError.Prohibido);
    public static readonly CodigoError MSH_001 = new("MSH-001", "El recurso solicitado no existe", CategoriaError.NoEncontrado);
    public static readonly CodigoError MSH_002 = new("MSH-002", "La operación no está permitida", CategoriaError.OperacionInvalida);
    public static readonly CodigoError MSH_003 = new("MSH-003", "El registro ya existe", CategoriaError.Conflicto);
    public static readonly CodigoError MSH_004 = new("MSH-004", "El servicio externo no está disponible", CategoriaError.ServicioExterno);

    // Errores de plataforma REST (CONVENCION_REST.md 2.1). SOAP no los usa.
    public static readonly CodigoError ERR_404 = new("ERR-404", "Ruta no encontrada", CategoriaError.NoEncontrado);
    public static readonly CodigoError ERR_405 = new("ERR-405", "Método no permitido", CategoriaError.MetodoNoPermitido);
    public static readonly CodigoError ERR_415 = new("ERR-415", "Tipo de contenido no soportado", CategoriaError.TipoNoSoportado);

    public static readonly CodigoError ERR_500 = new("ERR-500", "Error interno del servidor", CategoriaError.Tecnico);

    /// <summary>Todas las entradas, en el orden del catálogo (equivale a <c>values()</c> de Java).</summary>
    public static readonly IReadOnlyList<CodigoError> Todos =
        [DATA_001, AUTH_001, CTA_001, CTA_002, CTA_004, CTA_005, CTA_006, CTA_007,
         AUTH_002, PERM_001, MSH_001, MSH_002, MSH_003, MSH_004, ERR_404, ERR_405, ERR_415, ERR_500];

    public string Codigo { get; }
    public string Mensaje { get; }
    public CategoriaError Categoria { get; }

    private CodigoError(string codigo, string mensaje, CategoriaError categoria)
    {
        Codigo = codigo;
        Mensaje = mensaje;
        Categoria = categoria;
    }

    public override string ToString() => Codigo;
}
