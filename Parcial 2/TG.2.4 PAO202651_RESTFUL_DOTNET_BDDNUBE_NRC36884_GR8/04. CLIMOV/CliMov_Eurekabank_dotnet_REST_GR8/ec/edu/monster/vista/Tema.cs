using Microsoft.Maui.Storage;

namespace ec.edu.monster.vista;

/// <summary>
/// Tema claro/oscuro de la identidad compartida GR8 (S8). La preferencia se guarda en el equipo y se aplica al
/// arrancar; sin preferencia guardada la aplicación sigue el tema del sistema. Las vistas XAML se actualizan solas
/// (<c>AppThemeBinding</c>); los pocos colores que se fijan por código escuchan <see cref="Cambio"/>.
/// </summary>
public static class Tema
{
    private const string Ajuste = "tema_oscuro";

    /// <summary>Se avisa cada vez que cambia el tema, para repintar lo que no se puede enlazar.</summary>
    public static event Action? Cambio;

    /// <summary>Tema que se está viendo: el elegido o, si no hay, el del sistema.</summary>
    public static bool EsOscuro => Application.Current?.RequestedTheme == AppTheme.Dark;

    /// <summary>Color de la paleta con ese nombre, en el tema que se está viendo: <c>Color("Error")</c>.</summary>
    public static Color Color(string nombre)
    {
        string clave = (EsOscuro ? "Oscuro" : "Claro") + nombre;
        return Application.Current?.Resources.TryGetValue(clave, out object? valor) == true && valor is Color color
            ? color
            : Colors.Transparent;
    }

    /// <summary>Degradado índigo→violeta de la marca (el mismo en los dos temas).</summary>
    public static Brush Degradado =>
        Application.Current?.Resources.TryGetValue("DegradadoMarca", out object? valor) == true && valor is Brush pincel
            ? pincel
            : new SolidColorBrush(Microsoft.Maui.Graphics.Color.FromArgb("#4F46E5"));

    /// <summary>Aplica la preferencia guardada; sin preferencia se mantiene el tema del sistema.</summary>
    public static void AplicarPreferencia()
    {
        if (Application.Current is null || !TryLeer(out bool oscuro))
        {
            return;
        }
        Application.Current.UserAppTheme = oscuro ? AppTheme.Dark : AppTheme.Light;
    }

    /// <summary>Cambia al otro tema, lo guarda y avisa. Devuelve el tema que quedó (verdadero si es oscuro).</summary>
    public static bool Alternar()
    {
        bool oscuro = !EsOscuro;
        if (Application.Current is not null)
        {
            Application.Current.UserAppTheme = oscuro ? AppTheme.Dark : AppTheme.Light;
        }
        try
        {
            Preferences.Default.Set(Ajuste, oscuro);
        }
        catch (Exception)
        {
            // El equipo no deja guardar preferencias: el tema vale igual para esta ejecución.
        }
        Notificar();
        return oscuro;
    }

    /// <summary>Avisa a las vistas que se fijaron un color por código (p. ej. al cambiar de tema).</summary>
    public static void Notificar() => Cambio?.Invoke();

    private static bool TryLeer(out bool oscuro)
    {
        oscuro = false;
        try
        {
            if (!Preferences.Default.ContainsKey(Ajuste))
            {
                return false;
            }
            oscuro = Preferences.Default.Get(Ajuste, false);
            return true;
        }
        catch (Exception)
        {
            return false;
        }
    }
}
