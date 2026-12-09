using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.vista;

namespace ec.edu.monster.mashup;

/// <summary>Composición y navegación del Mashup, aparte de las de la ventanilla.</summary>
public sealed class ModuloMashup
{
    private readonly PaginaMashup _pagina = new();
    private readonly SesionMashup _sesion = new();
    private readonly MashupServicio _servicio;
    private readonly LoginMashupControlador _login;
    private readonly PanelMashupControlador _panel;
    private readonly PerfilMashupControlador _perfil;
    private readonly CuentasMashupControlador _cuentas;
    private readonly MovimientosMashupControlador _movimientos;
    private readonly ConversionMashupControlador _conversion;
    private readonly PagoQrMashupControlador _pagoQr;
    private readonly ConfirmarPagoMashupControlador _confirmar;
    private readonly ComprobanteMashupControlador _comprobante;
    private readonly HistorialPagosMashupControlador _historial;
    private readonly ComerciosMashupControlador _comercios;
    private readonly QrComercioMashupControlador _qr;
    private (ComercioDto Comercio, string IdQr)? _qrElegido;
    private readonly AgenciasMashupControlador _agencias;
    private readonly Dictionary<PantallaMashup, View> _vistas;
    private PantallaMashup _actual;
    private PantallaMashup _origenComprobante = PantallaMashup.Panel;
    private readonly Action<Page> _mostrarPagina;

    public ModuloMashup(Action<Page> mostrarPagina, Action alVolverAlSoa)
    {
        _mostrarPagina = mostrarPagina;
        _servicio = new MashupServicio(MashupClienteApi.Crear(), _sesion);
        _login = new LoginMashupControlador(_servicio, () => Ir(PantallaMashup.Panel), alVolverAlSoa);
        _panel = new PanelMashupControlador(_servicio);
        void SesionNoValida()
        {
            CerrarSesion();
            _login.MostrarError(TextosMashup.SesionNoValida);
        }
        _perfil = new PerfilMashupControlador(_servicio, SesionNoValida);
        _cuentas = new CuentasMashupControlador(_servicio, id => Ir(PantallaMashup.Movimientos, id), SesionNoValida);
        _movimientos = new MovimientosMashupControlador(_servicio, SesionNoValida);
        _conversion = new ConversionMashupControlador(_servicio, SesionNoValida);
        _pagoQr = new PagoQrMashupControlador(token => Ir(PantallaMashup.ConfirmarPago, token));
        _confirmar = new ConfirmarPagoMashupControlador(_servicio,
            referencia => VerComprobante(referencia, PantallaMashup.Panel),
            motivo =>
            {
                Ir(PantallaMashup.PagoQr);
                _pagoQr.MostrarError(motivo);
            },
            () => Ir(PantallaMashup.PagoQr), SesionNoValida);
        _comprobante = new ComprobanteMashupControlador(_servicio, () => Ir(PantallaMashup.HistorialPagos),
            SesionNoValida);
        _historial = new HistorialPagosMashupControlador(_servicio,
            referencia => VerComprobante(referencia, PantallaMashup.HistorialPagos), SesionNoValida);
        _comercios = new ComerciosMashupControlador(_servicio, (comercio, idQr) =>
        {
            _qrElegido = (comercio, idQr);
            Ir(PantallaMashup.QrComercio);
        }, SesionNoValida);
        _qr = new QrComercioMashupControlador(_servicio, SesionNoValida);
        _agencias = new AgenciasMashupControlador(_servicio, SesionNoValida);
        // Al terminar una llamada se vuelve arriba, donde están el aviso y el resultado.
        foreach (ControladorBase controlador in new ControladorBase[] { _movimientos, _conversion, _confirmar, _comercios, _qr })
        {
            controlador.PropertyChanged += (_, e) =>
            {
                if (e.PropertyName == nameof(ControladorBase.Ocupado) && !controlador.Ocupado)
                {
                    _pagina.SubirAlInicio();
                }
            };
        }
        _vistas = new()
        {
            [PantallaMashup.Login] = new LoginMashupVista(_login),
            [PantallaMashup.Panel] = new PanelMashupVista(_panel, pantalla => Ir(pantalla)),
            [PantallaMashup.Cuentas] = new CuentasMashupVista(_cuentas),
            [PantallaMashup.Movimientos] = new MovimientosMashupVista(_movimientos),
            [PantallaMashup.Conversion] = new ConversionMashupVista(_conversion),
            [PantallaMashup.Perfil] = new PerfilMashupVista(_perfil),
            [PantallaMashup.PagoQr] = new PagoQrMashupVista(_pagoQr),
            [PantallaMashup.ConfirmarPago] = new ConfirmarPagoMashupVista(_confirmar),
            [PantallaMashup.Comprobante] = new ComprobanteMashupVista(_comprobante),
            [PantallaMashup.HistorialPagos] = new HistorialPagosMashupVista(_historial),
            [PantallaMashup.Comercios] = new ComerciosMashupVista(_comercios),
            [PantallaMashup.QrComercio] = new QrComercioMashupVista(_qr),
            [PantallaMashup.Agencias] = new AgenciasMashupVista(_agencias)
        };
        _pagina.VolverSolicitado += () => Ir(_actual switch
        {
            PantallaMashup.ConfirmarPago => PantallaMashup.PagoQr,
            PantallaMashup.Comprobante => _origenComprobante,
            PantallaMashup.QrComercio => PantallaMashup.Comercios,
            _ => PantallaMashup.Panel
        });
        _pagina.SalidaSolicitada += alVolverAlSoa;
        _pagina.CierreSolicitado += () =>
        {
            CerrarSesion();
            _login.MostrarExito(TextosMashup.SesionCerrada);
        };
    }

    /// <summary>Entra al Mashup: al panel si su sesión sigue activa; si no, al acceso.</summary>
    public void Abrir()
    {
        Ir(_sesion.EstaActiva ? PantallaMashup.Panel : PantallaMashup.Login);
        _mostrarPagina(_pagina);
    }

    private void CerrarSesion()
    {
        _servicio.CerrarSesion();
        Ir(PantallaMashup.Login);
    }

    private void VerComprobante(string referencia, PantallaMashup origen)
    {
        _origenComprobante = origen;
        Ir(PantallaMashup.Comprobante, referencia);
    }

    private void Ir(PantallaMashup pantalla, string? dato = null)
    {
        _actual = pantalla;
        ControladorBase controlador = pantalla switch
        {
            PantallaMashup.Login => _login,
            PantallaMashup.Panel => _panel,
            PantallaMashup.Cuentas => _cuentas,
            PantallaMashup.Movimientos => _movimientos,
            PantallaMashup.Conversion => _conversion,
            PantallaMashup.PagoQr => _pagoQr,
            PantallaMashup.ConfirmarPago => _confirmar,
            PantallaMashup.Comprobante => _comprobante,
            PantallaMashup.HistorialPagos => _historial,
            PantallaMashup.Comercios => _comercios,
            PantallaMashup.QrComercio => _qr,
            PantallaMashup.Agencias => _agencias,
            _ => _perfil
        };
        controlador.AlMostrar();
        _pagina.Mostrar(pantalla, _vistas[pantalla]);
        _ = pantalla switch
        {
            PantallaMashup.Perfil => _perfil.CargarAsync(),
            PantallaMashup.Cuentas => _cuentas.CargarAsync(),
            PantallaMashup.Movimientos => _movimientos.ConsultarAsync(dato),
            PantallaMashup.Conversion => _conversion.CargarAsync(),
            PantallaMashup.ConfirmarPago => _confirmar.AbrirAsync(dato!),
            PantallaMashup.Comprobante => _comprobante.CargarAsync(dato!),
            PantallaMashup.HistorialPagos => _historial.CargarAsync(),
            PantallaMashup.Comercios => _comercios.CargarAsync(),
            PantallaMashup.QrComercio => _qr.CargarAsync(_qrElegido!.Value.Comercio, _qrElegido.Value.IdQr),
            PantallaMashup.Agencias => _agencias.CargarAsync(),
            _ => Task.CompletedTask
        };
    }
}
