using ec.edu.monster.api;
using ec.edu.monster.controlador;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Cuentas, movimientos y conversión del Mashup móvil, con un servidor simulado por ruta.</summary>
public class MashupBancaPruebas
{
    private sealed class ServidorFalso : ITransporte
    {
        public List<string> Rutas { get; } = [];
        public bool FallaLaTasa { get; set; }
        public bool FallaLaRelectura { get; set; }
        private bool _operado;

        public Task<RespuestaHttp> EnviarAsync(string metodo, string ruta, string? cuerpoJson, string? autorizacion)
        {
            Rutas.Add(metodo + " " + ruta);
            if ((FallaLaTasa && ruta.Contains("conversion")) || (FallaLaRelectura && _operado && metodo == "GET"))
            {
                return Task.FromResult(new RespuestaHttp(502,
                    "{\"estado\":\"ERROR\",\"codigo\":\"MSH-004\",\"mensaje\":\"Servicio no disponible\"}"));
            }
            string datos;
            if (metodo == "POST")
            {
                _operado = true;
                datos = "{\"tipo\":\"DEPOSITO\",\"valor\":\"5.00\",\"saldoAnterior\":\"10.00\",\"saldoNuevo\":\"15.00\"," +
                        "\"numeroCuenta\":\"22\",\"moneda\":\"USD\"}";
            }
            else if (ruta.EndsWith("movimientos"))
            {
                datos = "[]";
            }
            else
            {
                datos = "[{\"id\":\"7\",\"numero\":\"22\",\"tipo\":\"AHORROS\",\"saldo\":\"10.00\",\"moneda\":\"USD\"," +
                        "\"estado\":\"ACTIVA\"}]";
            }
            return Task.FromResult(new RespuestaHttp(200, "{\"estado\":\"OK\",\"datos\":" + datos + "}"));
        }
    }

    private static MashupServicio Servicio(ServidorFalso servidor)
    {
        var sesion = new SesionMashup();
        sesion.Iniciar("monster", "monster9", new UsuarioMashup("4", "Mike", "CLIENTE"));
        return new MashupServicio(new MashupClienteApi(servidor), sesion);
    }

    [Fact]
    public async Task Sin_cuenta_pedida_se_consulta_la_primera()
    {
        var servidor = new ServidorFalso();
        var controlador = new MovimientosMashupControlador(Servicio(servidor), () => { });

        await controlador.ConsultarAsync(null);

        Assert.Equal("7", controlador.Cuenta?.Id);
        Assert.True(controlador.PuedeOperar);
        Assert.Contains("GET mashup/cuentas/7/movimientos", servidor.Rutas);
    }

    [Fact]
    public async Task Una_cuenta_ajena_avisa_que_no_existe()
    {
        var controlador = new MovimientosMashupControlador(Servicio(new ServidorFalso()), () => { });

        await controlador.ConsultarAsync("99");

        Assert.Null(controlador.Cuenta);
        Assert.Equal(EstadoZona.Error, controlador.Estado);
    }

    [Theory]
    [InlineData(false)]
    [InlineData(true)]
    public async Task Un_deposito_registrado_siempre_deja_su_tarjeta(bool fallaLaRelectura)
    {
        var servidor = new ServidorFalso { FallaLaRelectura = fallaLaRelectura };
        var controlador = new MovimientosMashupControlador(Servicio(servidor), () => { });
        await controlador.ConsultarAsync(null);
        controlador.Valor = "5";

        await controlador.RegistrarAsync();

        Assert.Contains("POST mashup/cuentas/7/depositos", servidor.Rutas);
        Assert.Equal("+USD 5.00", controlador.Resultado?.MontoTexto);
        Assert.Equal("", controlador.Valor);
    }

    [Fact]
    public async Task Si_falla_la_tasa_el_saldo_se_muestra_con_el_error()
    {
        var controlador = new ConversionMashupControlador(Servicio(new ServidorFalso { FallaLaTasa = true }), () => { });
        await controlador.CargarAsync();

        await controlador.ConvertirCuentaAsync();

        Assert.Equal("USD 10.00", controlador.Saldo);
        Assert.False(controlador.HayConversion);
        Assert.Equal("Servicio no disponible", controlador.Mensaje);
    }
}
