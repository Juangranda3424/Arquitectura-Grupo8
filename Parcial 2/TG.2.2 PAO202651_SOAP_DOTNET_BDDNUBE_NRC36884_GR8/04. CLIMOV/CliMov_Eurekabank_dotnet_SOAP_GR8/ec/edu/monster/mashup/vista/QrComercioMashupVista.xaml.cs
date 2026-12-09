using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

/// <summary>Muestra el QR y permite guardarlo en la galería o compartirlo.</summary>
public partial class QrComercioMashupVista : ContentView
{
    private readonly QrComercioMashupControlador _controlador;

    public QrComercioMashupVista(QrComercioMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = _controlador = controlador;
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(QrComercioMashupControlador.Imagen))
            {
                byte[]? png = controlador.Imagen;
                Codigo.Source = png is null ? null : ImageSource.FromStream(() => new MemoryStream(png));
            }
        };
    }

    private async void AlDescargar(object? sender, EventArgs e)
    {
        if (_controlador.Imagen is not { } png)
        {
            return;
        }
        try
        {
#if ANDROID
            if (OperatingSystem.IsAndroidVersionAtLeast(29))
            {
                await GuardarEnGaleriaAsync(png, _controlador.NombreArchivo);
                _controlador.MostrarExito(TextosMashup.ImagenGuardada);
                return;
            }
#endif
            // En versiones anteriores guardar exigiría permiso de almacenamiento: se ofrece compartir.
            await CompartirAsync(png);
        }
        catch (Exception)
        {
            _controlador.MostrarError(TextosMashup.ImagenNoGuardada);
        }
    }

    private async void AlCompartir(object? sender, EventArgs e)
    {
        if (_controlador.Imagen is not { } png)
        {
            return;
        }
        try
        {
            await CompartirAsync(png);
        }
        catch (Exception)
        {
            _controlador.MostrarError(TextosMashup.ImagenNoCompartida);
        }
    }

    private async Task CompartirAsync(byte[] png)
    {
        string ruta = Path.Combine(FileSystem.CacheDirectory, _controlador.NombreArchivo);
        await File.WriteAllBytesAsync(ruta, png);
        await Share.Default.RequestAsync(new ShareFileRequest
        {
            Title = TextosMashup.CompartirQr,
            File = new ShareFile(ruta, "image/png")
        });
    }

#if ANDROID
    [System.Runtime.Versioning.SupportedOSPlatform("android29.0")]
    private static async Task GuardarEnGaleriaAsync(byte[] png, string nombre)
    {
        var resolvedor = Android.App.Application.Context.ContentResolver!;
        var datos = new Android.Content.ContentValues();
        datos.Put(Android.Provider.MediaStore.IMediaColumns.DisplayName, nombre);
        datos.Put(Android.Provider.MediaStore.IMediaColumns.MimeType, "image/png");
        datos.Put(Android.Provider.MediaStore.IMediaColumns.RelativePath, "Pictures/EurekaBank");
        var destino = resolvedor.Insert(Android.Provider.MediaStore.Images.Media.ExternalContentUri!, datos)
            ?? throw new IOException();
        using Stream salida = resolvedor.OpenOutputStream(destino) ?? throw new IOException();
        await salida.WriteAsync(png);
    }
#endif
}
