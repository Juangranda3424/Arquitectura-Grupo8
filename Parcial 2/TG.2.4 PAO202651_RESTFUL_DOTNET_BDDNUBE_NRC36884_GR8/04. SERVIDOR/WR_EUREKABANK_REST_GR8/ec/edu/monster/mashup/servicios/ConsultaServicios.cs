using System.Text.RegularExpressions;
using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.excepciones;
using ec.edu.monster.mashup.integracion;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.servicios;

public partial class ConversionServicio(IProveedorTasas proveedor, ILogger<ConversionServicio> registro)
{
    public const string ImporteInvalido = "El importe no puede ser negativo";
    public const string MonedaInvalida = "Código de moneda inválido";
    public const string MonedaNoAdmitida = "El servicio de tasas no admite esa moneda";
    public const string NoDisponible = "El servicio de tasas de cambio no está disponible. Inténtelo más tarde";

    [GeneratedRegex(@"^[A-Z]{3}\z")]
    private static partial Regex Codigo();

    public Conversion Convertir(decimal importe, string? origen, string? destino)
    {
        if (importe < 0)
        {
            throw new ExcepcionNegocio(TipoError.Validacion, ImporteInvalido);
        }
        if (origen is null || destino is null || !Codigo().IsMatch(origen) || !Codigo().IsMatch(destino))
        {
            throw new ExcepcionNegocio(TipoError.Validacion, MonedaInvalida);
        }
        if (origen == destino)
        {
            return new Conversion(importe, origen, destino, 1m, null, Calcular(importe, 1m));
        }
        try
        {
            TasaCambio tasa = proveedor.ObtenerTasa(origen, destino);
            return new Conversion(importe, origen, destino, tasa.Tasa, tasa.Fecha, Calcular(importe, tasa.Tasa));
        }
        catch (ExcepcionProveedor e) when (e.MonedaNoAdmitida)
        {
            throw new ExcepcionNegocio(TipoError.Validacion, MonedaNoAdmitida);
        }
        catch (ExcepcionProveedor e)
        {
            registro.LogWarning(e, "No se pudo consultar la tasa");
            throw new ExcepcionNegocio(TipoError.ServicioExterno, NoDisponible);
        }
    }

    private static decimal Calcular(decimal importe, decimal tasa) =>
        Math.Round(importe * tasa, 2, MidpointRounding.AwayFromZero);
}

public class AgenciaServicio(IAgenciaRepositorio agencias, ILogger<AgenciaServicio> registro)
{
    /// <summary>Agencias activas que se pueden situar en el mapa.</summary>
    public IReadOnlyList<Agencia> Disponibles() => agencias.ListarActivas().Where(Situable).ToList();

    private bool Situable(Agencia agencia)
    {
        bool valida = Math.Abs(agencia.Latitud) <= 90 && Math.Abs(agencia.Longitud) <= 180;
        if (!valida)
        {
            registro.LogWarning("Agencia excluida del mapa por coordenadas inválidas: {Codigo}", agencia.Codigo);
        }
        return valida;
    }
}
