using System.Globalization;
using ec.edu.monster.api;
using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Armado de peticiones y lectura de respuestas, sin red (el mapeo JSON ↔ DTO no anota los DTO).</summary>
public class TraductorApiPruebas
{
    private const string Ok = "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\"";

    // ------------------------------------------------------------------ armado

    [Theory]
    [InlineData("00100001", "00100001")]
    [InlineData("a b", "a%20b")]
    [InlineData("a/b", "a%2Fb")]
    [InlineData("ñ", "%C3%B1")]
    public void LasVariablesDeRutaSeCodifican(string segmento, string esperado)
    {
        Assert.Equal(esperado, TraductorApi.Codificar(segmento));
    }

    [Fact]
    public void LaAutorizacionBasicEsBase64DeUsuarioDosPuntosClave()
    {
        Assert.Equal("Basic Y3JvbWVybzpjaGljaG8=", TraductorApi.AutorizacionBasic("cromero", "chicho"));
    }

    [Fact]
    public void LaAutorizacionBasicCodificaEnUtf8()
    {
        Assert.Equal("Basic Y3JvbWVybzpjbGF2w6k=", TraductorApi.AutorizacionBasic("cromero", "clavé"));
    }

    [Fact]
    public void ElCuerpoEsUnObjetoJsonDeTexto()
    {
        Assert.Equal("{\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\"}",
            TraductorApi.Cuerpo("cuentaDestino", "00200002", "importe", "200.00"));
    }

    [Fact]
    public void ElCuerpoEscapaLasComillasYConservaLasTildes()
    {
        Assert.Equal("{\"clave\":\"a\\\"b é\"}", TraductorApi.Cuerpo("clave", "a\"b é"));
    }

    // ------------------------------------------------------------------ lectura

    [Fact]
    public void UnLoginExitosoSeLeeConSusNombresCamelCase()
    {
        string json = Ok + ",\"codigoEmpleado\":\"0001\",\"paterno\":\"Romero\",\"materno\":\"Castillo\","
            + "\"nombre\":\"Carlos\",\"ciudad\":\"Lima\",\"usuario\":\"cromero\"}";

        RespuestaLoginDto dto = TraductorApi.Leer<RespuestaLoginDto>(new RespuestaHttp(200, json));

        Assert.True(dto.EsOk);
        Assert.Equal("200", dto.Codigo);
        Assert.Equal("Operación exitosa", dto.Mensaje);
        Assert.Equal("0001", dto.CodigoEmpleado);
        Assert.Equal("Romero", dto.Paterno);
        Assert.Equal("cromero", dto.Usuario);
        Assert.Null(dto.Direccion);
    }

    [Fact]
    public void LosNombresSeLeenSinDistinguirMayusculas()
    {
        var dto = TraductorApi.Leer<RespuestaDepositoDto>(new RespuestaHttp(200,
            "{\"Estado\":\"OK\",\"CODIGO\":\"200\",\"mensaje\":\"m\",\"saldoNuevo\":\"7100.50\"}"));

        Assert.True(dto.EsOk);
        Assert.Equal("7100.50", dto.SaldoNuevo);
    }

    [Fact]
    public void LosCamposDesconocidosSeIgnoran()
    {
        var dto = TraductorApi.Leer<RespuestaDepositoDto>(new RespuestaHttp(200,
            "{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"m\",\"campoNuevo\":\"x\"}"));

        Assert.True(dto.EsOk);
    }

    [Fact]
    public void LaListaDeMovimientosSeRellenaAunqueSeaDeSoloLectura()
    {
        // Populate: sin él System.Text.Json deja vacía una colección sin setter.
        string json = Ok + ",\"movimientos\":["
            + "{\"codigoCuenta\":\"00100001\",\"numeroMovimiento\":\"2\",\"fecha\":\"2022-01-06\","
            + "\"tipoMovimiento\":\"003\",\"accion\":\"Ingreso\",\"importe\":\"100.00\",\"empleadoNombre\":\"Carlos Romero\"},"
            + "{\"codigoCuenta\":\"00100001\",\"numeroMovimiento\":\"1\",\"fecha\":\"2022-01-05\","
            + "\"tipoMovimiento\":\"009\",\"accion\":\"Salida\",\"importe\":\"5.50\",\"empleadoNombre\":\"Carlos Romero\","
            + "\"cuentaReferencia\":\"00200001\"}]}";

        RespuestaMovimientosDto dto = TraductorApi.Leer<RespuestaMovimientosDto>(new RespuestaHttp(200, json));

        Assert.Equal(2, dto.Movimientos.Count);
        Assert.Equal("2", dto.Movimientos[0].NumeroMovimiento);
        Assert.Null(dto.Movimientos[0].CuentaReferencia);
        Assert.Equal("00200001", dto.Movimientos[1].CuentaReferencia);
        Assert.Equal("5.50", dto.Movimientos[1].Importe);
    }

    [Fact]
    public void UnaListaVaciaOAusenteQuedaVacia()
    {
        var vacia = TraductorApi.Leer<RespuestaMovimientosDto>(new RespuestaHttp(404,
            "{\"estado\":\"ERROR\",\"codigo\":\"CTA-001\",\"mensaje\":\"La cuenta no existe\",\"movimientos\":[]}"));
        var ausente = TraductorApi.Leer<RespuestaMovimientosDto>(new RespuestaHttp(404,
            "{\"estado\":\"ERROR\",\"codigo\":\"CTA-001\",\"mensaje\":\"La cuenta no existe\"}"));

        Assert.Empty(vacia.Movimientos);
        Assert.Empty(ausente.Movimientos);
    }

    [Theory]
    [InlineData(400, "DATA-001", "El campo importe es obligatorio")]
    [InlineData(401, "AUTH-001", "Usuario o clave incorrectos")]
    [InlineData(404, "CTA-001", "La cuenta no existe")]
    [InlineData(404, "CTA-007", "La cuenta destino no existe")]
    [InlineData(422, "CTA-004", "Saldo insuficiente")]
    [InlineData(500, "ERR-500", "Error interno del servidor")]
    [InlineData(404, "ERR-404", "Ruta no encontrada")]
    [InlineData(405, "ERR-405", "Método no permitido")]
    [InlineData(415, "ERR-415", "Tipo de contenido no soportado")]
    public void LaEnvolturaSeLeeTambienConUnHttpDeError(int http, string codigo, string mensaje)
    {
        string json = "{\"estado\":\"ERROR\",\"codigo\":\"" + codigo + "\",\"mensaje\":\"" + mensaje + "\"}";

        var dto = TraductorApi.Leer<RespuestaDepositoDto>(new RespuestaHttp(http, json));

        Assert.False(dto.EsOk);
        Assert.Equal(codigo, dto.Codigo);
        Assert.Equal(mensaje, dto.Mensaje);
    }

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("   ")]
    [InlineData("<html><body>502 Bad Gateway</body></html>")]
    [InlineData("{no es json")]
    [InlineData("[1, 2]")]
    [InlineData("null")]
    [InlineData("{\"codigo\":\"200\",\"mensaje\":\"sin estado\"}")]
    public void UnCuerpoIlegibleDaSrv000ConElCodigoHttp(string? cuerpo)
    {
        ExcepcionServicio e = Assert.Throws<ExcepcionServicio>(() =>
            TraductorApi.Leer<RespuestaDepositoDto>(new RespuestaHttp(502, cuerpo)));

        Assert.Equal("SRV-000", e.Codigo);
        Assert.True(e.RespuestaIlegible);
        Assert.Equal("No se pudo interpretar la respuesta del servidor (HTTP 502)", e.Message);
    }

    // ------------------------------------------------------------------ red

    [Fact]
    public async Task UnaLlamadaCorrectaDevuelveElDtoYPasaLosDatosAlTransporte()
    {
        var transporte = new TransporteFalso(200, Ok + ",\"saldoNuevo\":\"10.00\"}");

        var dto = await TraductorApi.LlamarAsync<RespuestaDepositoDto>(transporte, "POST", "cuentas/1/depositos",
            "{\"importe\":\"10\"}", "Basic abc");

        Assert.Equal("10.00", dto.SaldoNuevo);
        Assert.Equal("POST", transporte.Metodo);
        Assert.Equal("cuentas/1/depositos", transporte.Ruta);
        Assert.Equal("{\"importe\":\"10\"}", transporte.CuerpoJson);
        Assert.Equal("Basic abc", transporte.Autorizacion);
    }

    public static TheoryData<Exception> FallosDeRed => new()
    {
        new HttpRequestException("sin conexión"),
        new TaskCanceledException("tiempo agotado"),
        new TimeoutException("tiempo agotado")
    };

    [Theory]
    [MemberData(nameof(FallosDeRed))]
    public async Task SinRespuestaDelServidorDaRed(Exception fallo)
    {
        var transporte = new TransporteFalso(fallo);

        ExcepcionServicio e = await Assert.ThrowsAsync<ExcepcionServicio>(() =>
            TraductorApi.LlamarAsync<RespuestaDepositoDto>(transporte, "GET", "x", null, null));

        Assert.Equal("RED", e.Codigo);
        Assert.True(e.ServidorNoDisponible);
        Assert.Equal("Servidor no disponible, intente más tarde", e.Message);
        Assert.Same(fallo, e.InnerException);
    }

    [Fact]
    public async Task UnaExcepcionDeProgramacionNoSeDisfrazaDeRed()
    {
        var transporte = new TransporteFalso(new InvalidOperationException("defecto"));

        await Assert.ThrowsAsync<InvalidOperationException>(() =>
            TraductorApi.LlamarAsync<RespuestaDepositoDto>(transporte, "GET", "x", null, null));
    }

    [Fact]
    public void ElMapeoNoDependeDeLaCulturaDelEquipo()
    {
        CultureInfo original = CultureInfo.CurrentCulture;
        try
        {
            CultureInfo.CurrentCulture = new CultureInfo("es-EC");
            var dto = TraductorApi.Leer<RespuestaDepositoDto>(new RespuestaHttp(200,
                Ok + ",\"saldoNuevo\":\"7100.50\"}"));

            Assert.Equal("7100.50", dto.SaldoNuevo);
        }
        finally
        {
            CultureInfo.CurrentCulture = original;
        }
    }
}
