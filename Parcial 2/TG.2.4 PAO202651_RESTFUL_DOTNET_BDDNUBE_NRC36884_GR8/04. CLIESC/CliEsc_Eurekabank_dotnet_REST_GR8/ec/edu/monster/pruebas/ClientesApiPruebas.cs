using ec.edu.monster.api;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Verbo, ruta, cuerpo y credenciales de cada operación (ENDPOINTS_REST.md 3), con un transporte falso.</summary>
public class ClientesApiPruebas
{
    private const string BasicCromero = "Basic Y3JvbWVybzpjaGljaG8=";
    private const string Ok = "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\"}";

    [Fact]
    public async Task LoginEnviaLasCredencialesEnElCuerpoYSinCabeceraAuthorization()
    {
        var transporte = new TransporteFalso(200, Ok);

        RespuestaLoginDto? dto = await new AutenticacionClienteApi(transporte).LoginAsync("cromero", "chicho");

        Assert.True(dto!.EsOk);
        Assert.Equal("POST", transporte.Metodo);
        Assert.Equal("auth/login", transporte.Ruta);
        Assert.Equal("{\"usuario\":\"cromero\",\"clave\":\"chicho\"}", transporte.CuerpoJson);
        Assert.Null(transporte.Autorizacion);
    }

    [Fact]
    public async Task DepositoEnviaElImporteEnElCuerpoYLasCredencialesEnBasic()
    {
        var transporte = new TransporteFalso(200, Ok);

        await new TransaccionClienteApi(transporte).RealizarDepositoAsync("00100001", "100.50", "cromero", "chicho");

        Assert.Equal("POST", transporte.Metodo);
        Assert.Equal("cuentas/00100001/depositos", transporte.Ruta);
        Assert.Equal("{\"importe\":\"100.50\"}", transporte.CuerpoJson);
        Assert.Equal(BasicCromero, transporte.Autorizacion);
    }

    [Fact]
    public async Task RetiroUsaSuPropiaRuta()
    {
        var transporte = new TransporteFalso(200, Ok);

        await new TransaccionClienteApi(transporte).RealizarRetiroAsync("00100001", "50", "cromero", "chicho");

        Assert.Equal("POST", transporte.Metodo);
        Assert.Equal("cuentas/00100001/retiros", transporte.Ruta);
        Assert.Equal("{\"importe\":\"50\"}", transporte.CuerpoJson);
        Assert.Equal(BasicCromero, transporte.Autorizacion);
    }

    [Fact]
    public async Task TransferenciaPoneElOrigenEnLaRutaYElDestinoEnElCuerpo()
    {
        var transporte = new TransporteFalso(200, Ok);

        await new TransaccionClienteApi(transporte)
            .RealizarTransferenciaAsync("00200001", "00200002", "200.00", "cromero", "chicho");

        Assert.Equal("POST", transporte.Metodo);
        Assert.Equal("cuentas/00200001/transferencias", transporte.Ruta);
        Assert.Equal("{\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\"}", transporte.CuerpoJson);
        Assert.Equal(BasicCromero, transporte.Autorizacion);
    }

    [Fact]
    public async Task MovimientosEsUnGetSinCuerpoYConCredencialesEnBasic()
    {
        var transporte = new TransporteFalso(200, Ok);

        await new ReporteClienteApi(transporte).ObtenerMovimientosAsync("00100001", "cromero", "chicho");

        Assert.Equal("GET", transporte.Metodo);
        Assert.Equal("cuentas/00100001/movimientos", transporte.Ruta);
        Assert.Null(transporte.CuerpoJson);
        Assert.Equal(BasicCromero, transporte.Autorizacion);
    }

    [Fact]
    public async Task LaVariableDeRutaSeCodificaYLaClaveNuncaViajaEnLaUrl()
    {
        var transporte = new TransporteFalso(200, Ok);

        await new TransaccionClienteApi(transporte).RealizarDepositoAsync("a b/c", "1", "cromero", "chicho");

        Assert.Equal("cuentas/a%20b%2Fc/depositos", transporte.Ruta);
        Assert.DoesNotContain("chicho", transporte.Ruta);
    }

    [Fact]
    public async Task UnErrorDeNegocioConHttp422LlegaComoDtoYNoComoExcepcion()
    {
        var transporte = new TransporteFalso(422,
            "{\"estado\":\"ERROR\",\"codigo\":\"CTA-004\",\"mensaje\":\"Saldo insuficiente\"}");

        RespuestaRetiroDto? dto = await new TransaccionClienteApi(transporte)
            .RealizarRetiroAsync("00100001", "9999", "cromero", "chicho");

        Assert.False(dto!.EsOk);
        Assert.Equal("CTA-004", dto.Codigo);
        Assert.Equal("Saldo insuficiente", dto.Mensaje);
    }

    [Fact]
    public async Task ElServidorCaidoLlegaComoRed()
    {
        var transporte = new TransporteFalso(new HttpRequestException("sin conexión"));

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() =>
            new ReporteClienteApi(transporte).ObtenerMovimientosAsync("00100001", "cromero", "chicho"));

        Assert.Equal("RED", e.Codigo);
    }
}
