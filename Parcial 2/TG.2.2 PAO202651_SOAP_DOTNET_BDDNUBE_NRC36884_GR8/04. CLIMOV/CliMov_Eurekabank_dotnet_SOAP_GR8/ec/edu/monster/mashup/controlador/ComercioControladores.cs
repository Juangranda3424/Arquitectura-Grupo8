using System.Windows.Input;
using ec.edu.monster.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.vista;

namespace ec.edu.monster.mashup.controlador;

/// <summary>Comercios (administrador): listado, registro y generación del código QR.</summary>
public class ComerciosMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private readonly Action<ComercioDto, string> _alVerQr;
    private IReadOnlyList<ComercioDto> _comercios = [];
    private bool _sinComercios;
    private string _nombre = "";
    private string _ruc = "";
    private string _direccion = "";
    private string _telefono = "";
    private string _correo = "";

    public ComerciosMashupControlador(MashupServicio servicio, Action<ComercioDto, string> alVerQr,
        Action alSesionNoValida) : base(alSesionNoValida)
    {
        _servicio = servicio;
        _alVerQr = alVerQr;
        RegistrarCommand = new Comando(() => _ = RegistrarAsync());
        VerQrCommand = new Comando(parametro =>
        {
            if (!Ocupado && parametro is ComercioDto { IdQR: { } idQr } comercio)
            {
                _alVerQr(comercio, idQr);
            }
        });
        GenerarQrCommand = new Comando(parametro =>
        {
            if (parametro is ComercioDto comercio)
            {
                _ = GenerarQrAsync(comercio);
            }
        });
    }

    public ICommand RegistrarCommand { get; }
    public ICommand VerQrCommand { get; }
    public ICommand GenerarQrCommand { get; }

    public IReadOnlyList<ComercioDto> Comercios
    {
        get => _comercios;
        private set => Asignar(ref _comercios, value);
    }

    public bool SinComercios
    {
        get => _sinComercios;
        private set => Asignar(ref _sinComercios, value);
    }

    public string Nombre
    {
        get => _nombre;
        set => Asignar(ref _nombre, value ?? "");
    }

    public string Ruc
    {
        get => _ruc;
        set => Asignar(ref _ruc, value ?? "");
    }

    public string Direccion
    {
        get => _direccion;
        set => Asignar(ref _direccion, value ?? "");
    }

    public string Telefono
    {
        get => _telefono;
        set => Asignar(ref _telefono, value ?? "");
    }

    public string Correo
    {
        get => _correo;
        set => Asignar(ref _correo, value ?? "");
    }

    public Task CargarAsync() => EjecutarAsync(TextosMashup.Consultando, _servicio.ComerciosAsync, Publicar);

    /// <summary>Las reglas las valida el servidor; si rechaza el registro se conserva lo escrito.</summary>
    public Task RegistrarAsync()
    {
        var solicitud = new SolicitudComercio(Nombre.Trim(), Ruc.Trim(), Direccion.Trim(), Telefono.Trim(),
            Correo.Trim());
        return EjecutarAsync(TextosMashup.Procesando, () => _servicio.RegistrarComercioAsync(solicitud), lista =>
        {
            Publicar(lista);
            LimpiarFormulario();
            MostrarExito(TextosMashup.ComercioRegistrado);
        });
    }

    public Task GenerarQrAsync(ComercioDto comercio) => EjecutarAsync(TextosMashup.Procesando,
        () => _servicio.GenerarQrAsync(comercio.Id), qr => _alVerQr(comercio, qr.IdQR));

    private void Publicar(List<ComercioDto> lista)
    {
        Comercios = lista;
        SinComercios = lista.Count == 0;
    }

    private void LimpiarFormulario() => Nombre = Ruc = Direccion = Telefono = Correo = "";

    public override void AlMostrar()
    {
        base.AlMostrar();
        Comercios = [];
        SinComercios = false;
        LimpiarFormulario();
    }
}

/// <summary>El código QR de un comercio. La vista se encarga de guardar y compartir la imagen.</summary>
public class QrComercioMashupControlador : ControladorBase
{
    private readonly MashupServicio _servicio;
    private string _nombre = "";
    private string _idComercio = "";
    private string _contenido = "";
    private byte[]? _imagen;

    public QrComercioMashupControlador(MashupServicio servicio, Action alSesionNoValida) : base(alSesionNoValida)
    {
        _servicio = servicio;
    }

    public string Nombre => _nombre;
    public string Contenido => _contenido;
    public byte[]? Imagen => _imagen;
    public bool HayImagen => _imagen is not null;
    public string NombreArchivo => "qr-comercio-" + _idComercio + ".png";

    public Task CargarAsync(ComercioDto comercio, string idQr) => EjecutarAsync(TextosMashup.Consultando, async () =>
    {
        QrDto qr = await _servicio.QrAsync(idQr);
        return (qr.Contenido, imagen: Convert.FromBase64String(qr.ImagenBase64));
    }, r => Publicar(comercio, r.Contenido, r.imagen));

    private void Publicar(ComercioDto? comercio, string contenido, byte[]? imagen)
    {
        _nombre = comercio?.Nombre ?? "";
        _idComercio = comercio?.Id ?? "";
        _contenido = contenido;
        _imagen = imagen;
        foreach (string propiedad in new[] { nameof(Nombre), nameof(Contenido), nameof(Imagen), nameof(HayImagen) })
        {
            OnPropertyChanged(propiedad);
        }
    }

    public override void AlMostrar()
    {
        base.AlMostrar();
        Publicar(null, "", null);
    }
}
