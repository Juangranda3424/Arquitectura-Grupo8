using System.Text.Json;
using ec.edu.monster.api.contrato;
using ec.edu.monster.excepciones;

namespace ec.edu.monster.api;

public sealed class CuerpoJson
{
    private readonly Dictionary<string, JsonElement> _campos;

    private CuerpoJson(Dictionary<string, JsonElement> campos)
    {
        _campos = campos;
    }

    /// <exception cref="ExcepcionMonster">DATA-001 si el cuerpo está vacío, no es JSON válido o no es un objeto.</exception>
    public static CuerpoJson Leer(string? cuerpo)
    {
        if (string.IsNullOrWhiteSpace(cuerpo))
        {
            throw CuerpoInvalido();
        }
        try
        {
            using JsonDocument documento = JsonDocument.Parse(cuerpo);
            if (documento.RootElement.ValueKind != JsonValueKind.Object)
            {
                throw CuerpoInvalido();
            }
            var campos = new Dictionary<string, JsonElement>(StringComparer.OrdinalIgnoreCase);
            foreach (JsonProperty propiedad in documento.RootElement.EnumerateObject())
            {
                campos[propiedad.Name] = propiedad.Value.Clone();
            }
            return new CuerpoJson(campos);
        }
        catch (JsonException)
        {
            throw CuerpoInvalido();
        }
    }

    /// <summary>
    /// Valor del campo como texto. Un texto JSON se entrega tal cual; un número o booleano, con su
    /// representación escrita (el validador decide); un objeto, una lista o un nulo, como <c>null</c>.
    /// </summary>
    public string? Texto(string campo)
    {
        if (!_campos.TryGetValue(campo, out JsonElement valor))
        {
            return null;
        }
        return valor.ValueKind switch
        {
            JsonValueKind.String => valor.GetString(),
            JsonValueKind.Number or JsonValueKind.True or JsonValueKind.False => valor.GetRawText(),
            _ => null
        };
    }

    private static ExcepcionMonster CuerpoInvalido() =>
        new(CodigoError.DATA_001, ConvencionRest.MensajeCuerpoInvalido);
}
