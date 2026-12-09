namespace ec.edu.monster.ws.contrato;

/// <summary>
/// Constantes de la convención SOAP (CONVENCION_SOAP.md). El espacio de nombres de destino (TNS)
/// se declara solo aquí y todo lo demás lo referencia (R2).
/// </summary>
public static class ConvencionSoap
{
    /// <summary>Espacio de nombres de destino de todos los servicios SOAP del equipo (R2).</summary>
    public const string Tns = "http://ws.monster.edu.ec/";

    public const string ServicioAutenticacion = "ServicioAutenticacion";
    public const string ServicioTransaccion = "ServicioTransaccion";
    public const string ServicioReporte = "ServicioReporte";
    public const string ServicioMashup = "ServicioMashup";

    /// <summary>Nombre fijo del único elemento de retorno de toda operación (R5).</summary>
    public const string Retorno = "respuesta";
}
