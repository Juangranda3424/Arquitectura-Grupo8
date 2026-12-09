using ec.edu.monster.api;
using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Pago con QR del Mashup móvil, con un servidor simulado.</summary>
public class MashupPagoPruebas
{
    private const string Token = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    private sealed class ServidorFalso : ITransporte
    {
        public List<string> Pagos { get; } = [];
        public bool QrRechazado { get; set; }
        public bool SinSaldo { get; set; }

        public Task<RespuestaHttp> EnviarAsync(string metodo, string ruta, string? cuerpoJson, string? autorizacion)
        {
            if (metodo == "POST")
            {
                Pagos.Add(cuerpoJson!);
            }
            if ((QrRechazado && ruta.Contains("comercio")) || (SinSaldo && metodo == "POST"))
            {
                return Task.FromResult(new RespuestaHttp(400,
                    "{\"estado\":\"ERROR\",\"codigo\":\"MSH-002\",\"mensaje\":\"Rechazado\"}"));
            }
            string datos = metodo == "POST" ? "{\"referencia\":\"EB-1\"}"
                : ruta.Contains("comercio") ? "{\"nombre\":\"Tienda\",\"ruc\":\"1\"}"
                : "[{\"id\":\"7\",\"numero\":\"22\",\"tipo\":\"AHORROS\",\"saldo\":\"10.00\",\"moneda\":\"USD\"," +
                  "\"estado\":\"ACTIVA\"}]";
            return Task.FromResult(new RespuestaHttp(200, "{\"estado\":\"OK\",\"datos\":" + datos + "}"));
        }
    }

    private static (ConfirmarPagoMashupControlador, List<string>) Confirmacion(ServidorFalso servidor)
    {
        var sesion = new SesionMashup();
        sesion.Iniciar("monster", "monster9", new UsuarioMashup("4", "Mike", "CLIENTE"));
        var avisos = new List<string>();
        var controlador = new ConfirmarPagoMashupControlador(
            new MashupServicio(new MashupClienteApi(servidor), sesion),
            referencia => avisos.Add("pagado " + referencia), motivo => avisos.Add("rechazado " + motivo),
            () => { }, () => { });
        return (controlador, avisos);
    }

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
        var (controlador, avisos) = Confirmacion(new ServidorFalso { QrRechazado = true });

        await controlador.AbrirAsync(Token);

        Assert.Equal(["rechazado Rechazado"], avisos);
    }

    [Fact]
    public async Task Reintentar_un_pago_repite_la_misma_clave()
    {
        var servidor = new ServidorFalso { SinSaldo = true };
        var (controlador, avisos) = Confirmacion(servidor);
        await controlador.AbrirAsync(Token);
        controlador.Importe = "5";

        await controlador.PagarAsync();
        servidor.SinSaldo = false;
        await controlador.PagarAsync();

        Assert.Equal(2, servidor.Pagos.Count);
        Assert.Equal(servidor.Pagos[0], servidor.Pagos[1]);
        Assert.Equal(["pagado EB-1"], avisos);
    }

    [Fact]
    public void Una_imagen_sin_codigo_no_devuelve_texto() =>
        Assert.Null(DecodificadorQr.Decodificar(new byte[40 * 40 * 4], 40, 40));
}
