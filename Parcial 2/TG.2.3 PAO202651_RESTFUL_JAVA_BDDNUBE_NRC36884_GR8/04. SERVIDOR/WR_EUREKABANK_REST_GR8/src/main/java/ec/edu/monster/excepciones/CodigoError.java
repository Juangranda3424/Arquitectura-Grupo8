package ec.edu.monster.excepciones;

/**
 * Catálogo de errores del servidor. Cada entrada define código, mensaje por defecto y categoría.
 * Un código nunca se reutiliza con otro significado.
 */
public enum CodigoError {

    DATA_001("DATA-001", "Dato de entrada inválido", Categoria.VALIDACION),

    AUTH_001("AUTH-001", "Usuario o clave incorrectos", Categoria.NO_AUTORIZADO),
    AUTH_002("AUTH-002", "Demasiados intentos fallidos. Espere unos minutos e inténtelo de nuevo",
            Categoria.NO_AUTORIZADO),
    PERM_001("PERM-001", "No tiene permiso para esta operación", Categoria.PROHIBIDO),

    CTA_001("CTA-001", "La cuenta no existe", Categoria.NO_ENCONTRADO),
    CTA_002("CTA-002", "La cuenta no está activa", Categoria.OPERACION_INVALIDA),
    CTA_004("CTA-004", "Saldo insuficiente", Categoria.OPERACION_INVALIDA),
    CTA_005("CTA-005", "No se puede transferir a la misma cuenta", Categoria.OPERACION_INVALIDA),
    CTA_006("CTA-006", "Las cuentas deben ser de la misma moneda", Categoria.OPERACION_INVALIDA),
    CTA_007("CTA-007", "La cuenta destino no existe", Categoria.NO_ENCONTRADO),

    // Mashup (genéricos: el mensaje específico viaja en la excepción)
    MSH_001("MSH-001", "El recurso solicitado no existe", Categoria.NO_ENCONTRADO),
    MSH_002("MSH-002", "La operación no está permitida", Categoria.OPERACION_INVALIDA),
    MSH_003("MSH-003", "El registro ya existe", Categoria.CONFLICTO),
    MSH_004("MSH-004", "El servicio externo no está disponible", Categoria.SERVICIO_EXTERNO),

    // Errores de plataforma REST (CONVENCION_REST.md 2.1). SOAP no los usa.
    ERR_404("ERR-404", "Ruta no encontrada", Categoria.NO_ENCONTRADO),
    ERR_405("ERR-405", "Método no permitido", Categoria.METODO_NO_PERMITIDO),
    ERR_415("ERR-415", "Tipo de contenido no soportado", Categoria.TIPO_NO_SOPORTADO),

    ERR_500("ERR-500", "Error interno del servidor", Categoria.TECNICO);

    public enum Categoria {
        VALIDACION, NO_ENCONTRADO, CONFLICTO, OPERACION_INVALIDA, NO_AUTORIZADO,
        METODO_NO_PERMITIDO, TIPO_NO_SOPORTADO, PROHIBIDO, SERVICIO_EXTERNO, TECNICO
    }

    private final String codigo;
    private final String mensaje;
    private final Categoria categoria;

    CodigoError(String codigo, String mensaje, Categoria categoria) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.categoria = categoria;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public Categoria getCategoria() {
        return categoria;
    }
}
