using ec.edu.monster.mashup.controlador;

namespace ec.edu.monster.mashup.vista;

/// <summary>
/// Agencias y rutas: la página del mapa del Mashup dentro de un WebView. Leaflet va empaquetado en la app; solo los
/// mosaicos de OpenStreetMap y las rutas de OSRM salen a internet. La página no conoce las credenciales: la app le
/// entrega las agencias ya consultadas. El mapa se crea al entrar y se destruye al salir.
/// </summary>
public partial class AgenciasMashupVista : ContentView
{
    private readonly AgenciasMashupControlador _controlador;
    private WebView? _web;
    private bool _paginaLista;
    private bool _entregado;

    public AgenciasMashupVista(AgenciasMashupControlador controlador)
    {
        InitializeComponent();
        BindingContext = _controlador = controlador;
        controlador.PropertyChanged += (_, e) =>
        {
            if (e.PropertyName == nameof(AgenciasMashupControlador.Guion))
            {
                _entregado = false;
                Entregar();
            }
        };
        Loaded += (_, _) => CrearMapa();
        Unloaded += (_, _) => DestruirMapa();
    }

    private void CrearMapa()
    {
        DestruirMapa();
        _web = new WebView();
        _web.HandlerChanged += (sender, _) => Configurar((WebView)sender!);
        Mapa.Content = _web;
    }

    private void DestruirMapa()
    {
        _paginaLista = false;
        _entregado = false;
        Mapa.Content = null;
        _web?.Handler?.DisconnectHandler();
        _web = null;
    }

    private void Entregar()
    {
        if (_web is null || !_paginaLista || _entregado || _controlador.Guion is not { } guion)
        {
            return;
        }
#if ANDROID
        if (_web.Handler?.PlatformView is Android.Webkit.WebView nativo)
        {
            nativo.EvaluateJavascript(guion, null);
            _entregado = true;
        }
#endif
    }

    private void Configurar(WebView web)
    {
#if ANDROID
        if (web.Handler?.PlatformView is not Android.Webkit.WebView nativo)
        {
            return;
        }
        var ajustes = nativo.Settings;
        // El mapa de Leaflet necesita JavaScript; la página es propia y va empaquetada en la app
        ajustes.JavaScriptEnabled = true;
        ajustes.AllowFileAccess = false;
        ajustes.AllowContentAccess = false;
        ajustes.SetGeolocationEnabled(true);
        ajustes.MixedContentMode = Android.Webkit.MixedContentHandling.NeverAllow;
        ajustes.SetSupportZoom(false);
        // OpenStreetMap exige identificar la aplicación en sus mosaicos
        ajustes.UserAgentString += " EurekaBankMashup/" + AppInfo.Current.VersionString;
        // Una negativa anterior no debe impedir volver a pedir la ubicación
        Android.Webkit.GeolocationPermissions.Instance?.Clear("https://" + ClienteWeb.Origen);
        nativo.SetWebViewClient(new ClienteWeb(() =>
        {
            if (ReferenceEquals(web, _web))
            {
                // El aviso puede llegar antes de que corran los guiones y repetirse: cada vez se vuelve a entregar
                // (la página reemplaza las agencias, no las duplica)
                _paginaLista = true;
                _entregado = false;
                Entregar();
            }
        }));
        nativo.SetWebChromeClient(new ClienteNavegador());
        nativo.LoadUrl("https://" + ClienteWeb.Origen + "/mashup/mapa.html");
#endif
    }

#if ANDROID
    /// <summary>Sirve los archivos empaquetados bajo un origen https propio, sin navegar a ninguna otra página.</summary>
    private sealed class ClienteWeb(Action alTerminar) : Android.Webkit.WebViewClient
    {
        public const string Origen = "appassets.androidplatform.net";

        public override Android.Webkit.WebResourceResponse? ShouldInterceptRequest(Android.Webkit.WebView? view,
            Android.Webkit.IWebResourceRequest? request)
        {
            var url = request?.Url;
            if (url?.Host != Origen)
            {
                return null; // mosaicos y rutas: los carga el WebView por la red
            }
            string ruta = url.Path ?? "";
            if (ruta.StartsWith("/mashup/") && !ruta.Contains(".."))
            {
                try
                {
                    var contenido = Android.App.Application.Context.Assets!.Open(ruta[1..]);
                    return new Android.Webkit.WebResourceResponse(Tipo(ruta), "UTF-8", contenido);
                }
                catch (Java.IO.IOException)
                {
                }
            }
            return new Android.Webkit.WebResourceResponse("text/plain", "UTF-8", 404, "No encontrado", null,
                new MemoryStream());
        }

        public override bool ShouldOverrideUrlLoading(Android.Webkit.WebView? view,
            Android.Webkit.IWebResourceRequest? request) => true;

        public override void OnPageFinished(Android.Webkit.WebView? view, string? url) => alTerminar();

        private static string Tipo(string ruta) => Path.GetExtension(ruta) switch
        {
            ".html" => "text/html",
            ".js" => "text/javascript",
            ".css" => "text/css",
            ".png" => "image/png",
            _ => "application/octet-stream"
        };
    }

    /// <summary>Pide el permiso de ubicación cuando la página quiere usarla.</summary>
    private sealed class ClienteNavegador : Android.Webkit.WebChromeClient
    {
        public override async void OnGeolocationPermissionsShowPrompt(string? origin,
            Android.Webkit.GeolocationPermissions.ICallback? callback)
        {
            bool concedido = false;
            try
            {
                concedido = await Permissions.RequestAsync<Permissions.LocationWhenInUse>() == PermissionStatus.Granted;
            }
            catch (Exception)
            {
                // Sin permiso la página ofrece marcar el punto o escribir las coordenadas
            }
            // La negativa se recuerda mientras dure la pantalla: sin eso el WebView vuelve a preguntar en bucle
            callback?.Invoke(origin, concedido, !concedido);
        }
    }
#endif
}
