using ec.edu.monster.api;
using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Comercios y QR del Mashup móvil, con el transporte simulado.</summary>
public class MashupComercioPruebas
{
    private static MashupServicio Servicio(TransporteFalso transporte)
    {
        var sesion = new SesionMashup();
        sesion.Iniciar("admin", "Admin123*", new UsuarioMashup("3", "Admin", "ADMIN"));
        return new MashupServicio(new MashupClienteApi(transporte), sesion);
    }

    [Fact]
    public async Task Un_registro_rechazado_conserva_lo_escrito()
    {
        var transporte = new TransporteFalso(409,
            "{\"estado\":\"ERROR\",\"codigo\":\"MSH-002\",\"mensaje\":\"RUC repetido\"}");
        var controlador = new ComerciosMashupControlador(Servicio(transporte), (_, _) => { }, () => { })
        {
            Nombre = "Tienda"
        };

        await controlador.RegistrarAsync();

        Assert.Equal("Tienda", controlador.Nombre);
        Assert.Equal("RUC repetido", controlador.Mensaje);
    }

    [Fact]
    public async Task Generar_un_qr_abre_el_codigo_nuevo()
    {
        var transporte = new TransporteFalso(200,
            "{\"estado\":\"OK\",\"datos\":{\"idQR\":\"9\",\"contenido\":\"x\",\"imagenBase64\":\"AQID\"}}");
        string? abierto = null;
        var controlador = new ComerciosMashupControlador(Servicio(transporte), (_, id) => abierto = id, () => { });
        var comercio = new ComercioDto("1", "Tienda", "1", "99", "ACTIVO", null, null);

        await controlador.GenerarQrAsync(comercio);

        Assert.Equal("mashup/comercios/1/qr", transporte.Ruta);
        Assert.Equal("9", abierto);

        var qr = new QrComercioMashupControlador(Servicio(transporte), () => { });
        await qr.CargarAsync(comercio, "9");
        Assert.Equal(new byte[] { 1, 2, 3 }, qr.Imagen);
        Assert.Equal("qr-comercio-1.png", qr.NombreArchivo);
    }

    [Fact]
    public void Solo_el_administrador_ve_los_comercios()
    {
        var panel = new PanelMashupControlador(Servicio(new TransporteFalso(200, "")));

        panel.AlMostrar();

        Assert.Equal(["Comercios", "Agencias y rutas", "Mi perfil"], panel.Opciones.Select(o => o.Titulo));
    }
}
