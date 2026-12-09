using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.ws;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Pago con QR del Mashup móvil, con el servicio SOAP simulado.</summary>
public class MashupPagoPruebas
{
    private const string Token = MashupSimulado.Token;

    private static ConfirmarPagoMashupControlador Confirmacion(Mock<IMashupCliente> cliente, List<string> avisos) =>
        new(MashupSimulado.Servicio(cliente), referencia => avisos.Add("pagado " + referencia),
            motivo => avisos.Add("rechazado " + motivo), () => { }, () => { });

    [Theory]
    [InlineData("EUREKABANK|PAY|" + Token, Token)]
    [InlineData("hola", null)]
    public void Leer_un_codigo_solo_comprueba_su_forma(string texto, string? esperado)
    {
        string? leido = null;
        var controlador = new PagoQrMashupControlador(t => leido = t);

        controlador.Leer(texto);

        Assert.Equal(esperado, leido);
        Assert.Equal(esperado is null ? EstadoZona.Error : EstadoZona.Ninguno, controlador.Estado);
    }

    [Fact]
    public async Task Un_qr_rechazado_vuelve_a_la_lectura_con_el_motivo()
    {
        var cliente = MashupSimulado.ConCuentas();
        cliente.Setup(c => c.IdentificarComercioAsync("monster", "monster9", Token))
            .ThrowsAsync(MashupSimulado.Error("MSH-002", "Rechazado"));
        var avisos = new List<string>();

        await Confirmacion(cliente, avisos).AbrirAsync(Token);

        Assert.Equal(["rechazado Rechazado"], avisos);
    }

    [Fact]
    public async Task Reintentar_un_pago_repite_la_misma_clave()
    {
        var cliente = MashupSimulado.ConCuentas();
        cliente.Setup(c => c.IdentificarComercioAsync("monster", "monster9", Token))
            .ReturnsAsync(new DatosComercioDto("Tienda", "1", null));
        var claves = new List<string>();
        cliente.Setup(c => c.PagarAsync("monster", "monster9", "7", Token, "5", Capture.In(claves)))
            .ThrowsAsync(MashupSimulado.Error("MSH-002", "Rechazado"));
        var avisos = new List<string>();
        var controlador = Confirmacion(cliente, avisos);
        await controlador.AbrirAsync(Token);
        controlador.Importe = "5";

        await controlador.PagarAsync();
        cliente.Setup(c => c.PagarAsync("monster", "monster9", "7", Token, "5", Capture.In(claves)))
            .ReturnsAsync(new ReferenciaDto("EB-1"));
        await controlador.PagarAsync();

        Assert.Equal(2, claves.Count);
        Assert.Equal(claves[0], claves[1]);
        Assert.Equal(["pagado EB-1"], avisos);
    }

    [Fact]
    public void Una_imagen_sin_codigo_no_devuelve_texto() =>
        Assert.Null(DecodificadorQr.Decodificar(new byte[40 * 40 * 4], 40, 40));
}
