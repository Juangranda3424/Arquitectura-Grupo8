using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ZXing.Net.Maui;
using ZXing.Net.Maui.Controls;

namespace ec.edu.monster.mashup.vista;

/// <summary>
/// Lectura del QR con la cámara, desde una imagen o a mano. La cámara solo existe mientras se está escaneando; el texto
/// leído se entrega al controlador, que decide.
/// </summary>
public partial class PagoQrMashupVista : ContentView
{
    private readonly PagoQrMashupControlador _controlador;
    private CameraBarcodeReaderView? _lector;

    public PagoQrMashupVista(PagoQrMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = _controlador = controlador;
        Unloaded += (_, _) => DetenerCamara();
    }

    private async void AlEscanear(object? sender, EventArgs e)
    {
        _controlador.OcultarEstado();
        try
        {
            if (!BarcodeScanning.IsSupported
                || await Permissions.RequestAsync<Permissions.Camera>() != PermissionStatus.Granted)
            {
                _controlador.MostrarError(TextosMashup.SinCamara);
                return;
            }
            DetenerCamara();
            _lector = new CameraBarcodeReaderView
            {
                Options = new BarcodeReaderOptions { Formats = BarcodeFormat.QrCode, AutoRotate = true, Multiple = false }
            };
            _lector.BarcodesDetected += AlDetectar;
            Camara.Content = _lector;
            PanelCamara.IsVisible = true;
            BotonEscanear.IsVisible = false;
        }
        catch (Exception)
        {
            DetenerCamara();
            _controlador.MostrarError(TextosMashup.SinCamara);
        }
    }

    /// <summary>Llega desde el hilo de la cámara y puede repetirse: solo se atiende la primera lectura.</summary>
    private void AlDetectar(object? sender, BarcodeDetectionEventArgs e)
    {
        string? texto = e.Results.FirstOrDefault()?.Value;
        if (texto is null)
        {
            return;
        }
        Dispatcher.Dispatch(() =>
        {
            if (_lector is not null && ReferenceEquals(sender, _lector))
            {
                DetenerCamara();
                _controlador.Leer(texto);
            }
        });
    }

    private void AlCancelarCamara(object? sender, EventArgs e) => DetenerCamara();

    private void DetenerCamara()
    {
        if (_lector is not null)
        {
            _lector.IsDetecting = false;
            _lector.BarcodesDetected -= AlDetectar;
            Camara.Content = null;
            _lector.Handler?.DisconnectHandler();
            _lector = null;
        }
        PanelCamara.IsVisible = false;
        BotonEscanear.IsVisible = true;
    }

    private async void AlCargarImagen(object? sender, EventArgs e)
    {
        DetenerCamara();
        _controlador.OcultarEstado();
        try
        {
            FileResult? archivo = await FilePicker.Default.PickAsync(new PickOptions { FileTypes = FilePickerFileType.Images });
            if (archivo is null)
            {
                return;
            }
            using Stream entrada = await archivo.OpenReadAsync();
            using var copia = new MemoryStream();
            await entrada.CopyToAsync(copia);
            byte[] bytes = copia.ToArray();
            string? texto = await Task.Run(() => LeerQr(bytes));
            if (texto is null)
            {
                _controlador.MostrarError(TextosMashup.ImagenSinQr);
            }
            else
            {
                _controlador.Leer(texto);
            }
        }
        catch (Exception)
        {
            _controlador.MostrarError(TextosMashup.ImagenIlegible);
        }
    }

    /// <summary>Decodifica el QR de la imagen, reducida si es muy grande para no agotar la memoria.</summary>
    private static string? LeerQr(byte[] imagen)
    {
#if ANDROID
        const int ladoMaximo = 1600;
        var opciones = new Android.Graphics.BitmapFactory.Options { InJustDecodeBounds = true };
        Android.Graphics.BitmapFactory.DecodeByteArray(imagen, 0, imagen.Length, opciones);
        int reduccion = 1;
        while (Math.Max(opciones.OutWidth, opciones.OutHeight) / reduccion > ladoMaximo)
        {
            reduccion *= 2;
        }
        opciones = new Android.Graphics.BitmapFactory.Options { InSampleSize = reduccion };
        using var mapa = Android.Graphics.BitmapFactory.DecodeByteArray(imagen, 0, imagen.Length, opciones)
            ?? throw new InvalidDataException();
        var pixeles = new int[mapa.Width * mapa.Height];
        mapa.GetPixels(pixeles, 0, mapa.Width, 0, 0, mapa.Width, mapa.Height);
        byte[] bytes = System.Runtime.InteropServices.MemoryMarshal.AsBytes<int>(pixeles).ToArray();
        return DecodificadorQr.Decodificar(bytes, mapa.Width, mapa.Height);
#else
        throw new PlatformNotSupportedException();
#endif
    }
}
