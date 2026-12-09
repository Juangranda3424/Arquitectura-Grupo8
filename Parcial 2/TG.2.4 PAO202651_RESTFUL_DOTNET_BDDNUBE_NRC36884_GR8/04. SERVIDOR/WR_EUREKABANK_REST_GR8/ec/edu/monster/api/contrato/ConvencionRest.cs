namespace ec.edu.monster.api.contrato;

public static class ConvencionRest
{
    /// <summary>Prefijo común de la API</summary>
    public const string Prefijo = "api";

    /// <summary>Tipo de contenido de toda respuesta</summary>
    public const string JsonUtf8 = "application/json; charset=utf-8";

    /// <summary>Valor de WWW-Authenticate en toda respuesta 401</summary>
    public const string DesafioBasic = "Basic realm=\"EurekaBank\"";

    /// <summary>Mensaje del DATA-001 por cuerpo ausente, mal formado o que no es un objeto JSON</summary>
    public const string MensajeCuerpoInvalido = "Cuerpo de la petición inválido";
}
