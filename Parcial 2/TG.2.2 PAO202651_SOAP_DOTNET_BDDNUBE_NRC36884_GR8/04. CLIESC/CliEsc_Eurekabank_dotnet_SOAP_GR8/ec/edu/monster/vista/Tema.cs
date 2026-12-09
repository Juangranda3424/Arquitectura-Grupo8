using System.Windows;

namespace ec.edu.monster.vista;

/// <summary>Modos de presentación de la identidad Grupo 8 (S8).</summary>
public enum ModoTema
{
    Claro,
    Oscuro
}

/// <summary>
/// Cambia el tema visual en caliente. El color de toda la aplicación vive en un solo diccionario de recursos
/// (<c>estilos/tema.xaml</c> para el claro y <c>estilos/tema-oscuro.xaml</c> para el oscuro, con las mismas claves):
/// aquí se sustituye uno por otro dentro de <see cref="Application.Resources"/> y todo lo que las vistas pintan con
/// DynamicResource se repinta sin recrearlas. El modo elegido se recuerda en disco con <see cref="PreferenciasTema"/>.
/// </summary>
public static class Tema
{
    private const string ArchivoClaro = "tema.xaml";
    private const string ArchivoOscuro = "tema-oscuro.xaml";

    /// <summary>Modo que se está mostrando ahora mismo.</summary>
    public static ModoTema Actual { get; private set; } = ModoTema.Claro;

    /// <summary>Avisa a las vistas (la ventana principal, para el botón del tema) de que el modo cambió.</summary>
    public static event Action<ModoTema>? Cambio;

    /// <summary>Pone el modo pedido, lo guarda y avisa del cambio. Sin aplicación (pruebas) solo recuerda el modo.</summary>
    public static void Aplicar(ModoTema modo) => Aplicar(modo, guardar: true);

    /// <summary>Cambia al modo contrario (botón del tema de la cabecera).</summary>
    public static void Alternar() => Aplicar(Actual == ModoTema.Oscuro ? ModoTema.Claro : ModoTema.Oscuro);

    /// <summary>Recupera el modo guardado la última vez (claro si no hay nada guardado) sin volver a escribirlo.</summary>
    public static void Iniciar() => Aplicar(PreferenciasTema.Leer(), guardar: false);

    private static void Aplicar(ModoTema modo, bool guardar)
    {
        Actual = modo;

        ResourceDictionary? recursos = Application.Current?.Resources;
        if (recursos is not null)
        {
            IList<ResourceDictionary> diccionarios = recursos.MergedDictionaries;
            int indice = -1;
            for (int i = 0; i < diccionarios.Count; i++)
            {
                string? origen = diccionarios[i].Source?.OriginalString;
                if (origen is not null && EsTema(origen))
                {
                    indice = i;
                    break;
                }
            }

            var tema = new ResourceDictionary { Source = Fuente(modo) };
            if (indice >= 0)
            {
                diccionarios[indice] = tema;
            }
            else
            {
                diccionarios.Insert(0, tema);
            }
        }

        if (guardar)
        {
            PreferenciasTema.Guardar(modo);
        }
        Cambio?.Invoke(modo);
    }

    private static bool EsTema(string origen) =>
        origen.EndsWith(ArchivoClaro, StringComparison.OrdinalIgnoreCase)
        || origen.EndsWith(ArchivoOscuro, StringComparison.OrdinalIgnoreCase);

    /// <summary>URI pack del diccionario del modo pedido, dentro del ensamblado del cliente.</summary>
    private static Uri Fuente(ModoTema modo)
    {
        string ensamblado = typeof(Tema).Assembly.GetName().Name ?? "CliEsc_Eurekabank_dotnet_SOAP_GR8";
        string archivo = modo == ModoTema.Oscuro ? ArchivoOscuro : ArchivoClaro;
        return new Uri(
            "pack://application:,,,/" + ensamblado + ";component/estilos/" + archivo,
            UriKind.Absolute);
    }
}
