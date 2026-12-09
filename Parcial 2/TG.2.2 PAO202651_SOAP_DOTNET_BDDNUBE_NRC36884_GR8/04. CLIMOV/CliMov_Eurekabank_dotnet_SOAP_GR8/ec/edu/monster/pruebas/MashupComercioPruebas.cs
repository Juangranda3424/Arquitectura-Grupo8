using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.ws;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Comercios y QR del Mashup móvil, con el servicio SOAP simulado.</summary>
public class MashupComercioPruebas
{
    private readonly Mock<IMashupCliente> _cliente = new();

    private MashupServicio Servicio => MashupSimulado.Servicio(_cliente, "ADMIN");

    [Fact]
    public async Task Un_registro_rechazado_conserva_lo_escrito()
    {
        _cliente.Setup(c => c.RegistrarComercioAsync("monster", "monster9", It.IsAny<SolicitudComercio>()))
            .ThrowsAsync(MashupSimulado.Error("MSH-002", "RUC repetido"));
        var controlador = new ComerciosMashupControlador(Servicio, (_, _) => { }, () => { }) { Nombre = "Tienda" };

        await controlador.RegistrarAsync();

        Assert.Equal("Tienda", controlador.Nombre);
        Assert.Equal("RUC repetido", controlador.Mensaje);
    }

    [Fact]
    public async Task Generar_un_qr_abre_el_codigo_nuevo()
    {
        var qr = new QrDto("9", "x", "AQID");
        _cliente.Setup(c => c.GenerarQrAsync("monster", "monster9", "1")).ReturnsAsync(qr);
        _cliente.Setup(c => c.QrAsync("monster", "monster9", "9")).ReturnsAsync(qr);
        string? abierto = null;
        var controlador = new ComerciosMashupControlador(Servicio, (_, id) => abierto = id, () => { });
        var comercio = new ComercioDto("1", "Tienda", "1", "99", "ACTIVO", null, null);

        await controlador.GenerarQrAsync(comercio);

        Assert.Equal("9", abierto);
        var pantalla = new QrComercioMashupControlador(Servicio, () => { });
        await pantalla.CargarAsync(comercio, "9");
        Assert.Equal(new byte[] { 1, 2, 3 }, pantalla.Imagen);
        Assert.Equal("qr-comercio-1.png", pantalla.NombreArchivo);
    }

    [Fact]
    public void Solo_el_administrador_ve_los_comercios()
    {
        var panel = new PanelMashupControlador(Servicio);

        panel.AlMostrar();

        Assert.Equal(["Comercios", "Agencias y rutas", "Mi perfil"], panel.Opciones.Select(o => o.Titulo));
    }
}
