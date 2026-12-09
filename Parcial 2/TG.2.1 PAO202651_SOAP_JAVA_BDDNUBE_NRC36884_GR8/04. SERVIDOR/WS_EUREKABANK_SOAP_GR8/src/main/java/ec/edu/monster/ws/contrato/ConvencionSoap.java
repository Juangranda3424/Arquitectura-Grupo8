package ec.edu.monster.ws.contrato;

/**
 * Constantes de la convención SOAP (CONVENCION_SOAP.md). El namespace de destino (TNS)
 * se declara solo aquí y todo lo demás lo referencia (R2).
 */
public final class ConvencionSoap {

    /** Namespace de destino de todos los servicios SOAP del equipo (R2). */
    public static final String TNS = "http://ws.monster.edu.ec/";

    public static final String SERVICIO_AUTENTICACION = "ServicioAutenticacion";
    public static final String SERVICIO_TRANSACCION = "ServicioTransaccion";
    public static final String SERVICIO_REPORTE = "ServicioReporte";
    public static final String SERVICIO_MASHUP = "ServicioMashup";

    /** Prefijo de la SOAPAction de cada servicio: TNS + servicio + "/" (R4). */
    public static final String ACCION_AUTENTICACION = TNS + SERVICIO_AUTENTICACION + "/";
    public static final String ACCION_TRANSACCION = TNS + SERVICIO_TRANSACCION + "/";
    public static final String ACCION_REPORTE = TNS + SERVICIO_REPORTE + "/";
    public static final String ACCION_MASHUP = TNS + SERVICIO_MASHUP + "/";

    /** Nombre fijo del único elemento de retorno de toda operación (R5). */
    public static final String RETORNO = "respuesta";

    private ConvencionSoap() {
    }
}
