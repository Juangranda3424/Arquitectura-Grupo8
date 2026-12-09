using System.Globalization;
using ec.edu.monster.api;
using ec.edu.monster.api.contrato;
using ec.edu.monster.dto;
using ec.edu.monster.modelo;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Forma exacta del JSON de cada respuesta (ENDPOINTS_REST.md 3 y 3.1), sin servidor.</summary>
public class RespuestasHttpPruebas : IDisposable
{
    private readonly CultureInfo _culturaOriginal = CultureInfo.CurrentCulture;

    public RespuestasHttpPruebas()
    {
        CultureInfo.CurrentCulture = new CultureInfo("es-EC");
    }

    public void Dispose()
    {
        CultureInfo.CurrentCulture = _culturaOriginal;
    }

    [Fact]
    public void UnDepositoExitosoSaleComoElEjemploDelContrato()
    {
        var datos = new OperacionCuentaRespuesta("00100001", 100.50m, 7000.00m, 7100.50m, 17);

        RespuestasHttp r = RespuestasHttp.De(CuentaMapeador.ARespuestaDeposito(Resultado.Exito(datos)));

        Assert.Equal(200, r.Http);
        Assert.Equal("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
            + "\"codigoCuenta\":\"00100001\",\"importe\":\"100.50\",\"saldoAnterior\":\"7000.00\","
            + "\"saldoNuevo\":\"7100.50\",\"numeroMovimiento\":\"17\"}", r.Json());
    }

    [Fact]
    public void UnRetiroTieneLosMismosCamposQueElDeposito()
    {
        var datos = new OperacionCuentaRespuesta("00100001", 50m, 7000m, 6950m, 18);

        string json = RespuestasHttp.De(CuentaMapeador.ARespuestaRetiro(Resultado.Exito(datos))).Json();

        Assert.Contains("\"saldoNuevo\":\"6950.00\",\"numeroMovimiento\":\"18\"}", json);
        Assert.StartsWith("{\"estado\":\"OK\",\"codigo\":\"200\",", json);
    }

    [Fact]
    public void UnErrorSoloLlevaLaEnvolturaYSuHttpDeCategoria()
    {
        RespuestasHttp r = RespuestasHttp.De(CuentaMapeador.ARespuestaDeposito(
            Resultado.Error<OperacionCuentaRespuesta>("CTA-004", "Saldo insuficiente")));

        Assert.Equal(422, r.Http);
        Assert.Equal("{\"estado\":\"ERROR\",\"codigo\":\"CTA-004\",\"mensaje\":\"Saldo insuficiente\"}", r.Json());
    }

    [Fact]
    public void UnErrorDeMovimientosLlevaLaListaVaciaNuncaAusente()
    {
        RespuestasHttp r = RespuestasHttp.De(MovimientoMapeador.ARespuestaMovimientos(
            Resultado.Error<List<MovimientoDetalleRespuesta>>("CTA-001", "La cuenta no existe")));

        Assert.Equal(404, r.Http);
        Assert.Equal("{\"estado\":\"ERROR\",\"codigo\":\"CTA-001\",\"mensaje\":\"La cuenta no existe\","
            + "\"movimientos\":[]}", r.Json());
    }

    [Fact]
    public void UnMovimientoOmiteLaCuentaDeReferenciaSiNoEsTransferencia()
    {
        var lista = new List<MovimientoDetalleRespuesta>
        {
            new("00100001", 2, new DateOnly(2022, 1, 6), "003", "Depósito", 100m, "Carlos Romero", null),
            new("00100001", 1, new DateOnly(2022, 1, 5), "009", "Transferencia", 5.5m, "Carlos Romero", "00200001")
        };

        string json = RespuestasHttp.De(MovimientoMapeador.ARespuestaMovimientos(Resultado.Exito(lista))).Json();

        Assert.Contains("{\"codigoCuenta\":\"00100001\",\"numeroMovimiento\":\"2\",\"fecha\":\"2022-01-06\","
            + "\"tipoMovimiento\":\"003\",\"accion\":\"Depósito\",\"importe\":\"100.00\","
            + "\"empleadoNombre\":\"Carlos Romero\"}", json);
        Assert.Contains("\"importe\":\"5.50\",\"empleadoNombre\":\"Carlos Romero\",\"cuentaReferencia\":\"00200001\"}", json);
    }

    [Fact]
    public void UnLoginExitosoNoLlevaClaveYOmiteLaDireccionNula()
    {
        var empleado = new Empleado("0001", "Romero", "Castillo", "Carlos", "Lima", null, "cromero");

        string json = RespuestasHttp.De(AutenticacionMapeador.ARespuestaLogin(Resultado.Exito(empleado))).Json();

        Assert.Equal("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
            + "\"codigoEmpleado\":\"0001\",\"paterno\":\"Romero\",\"materno\":\"Castillo\","
            + "\"nombre\":\"Carlos\",\"ciudad\":\"Lima\",\"usuario\":\"cromero\"}", json);
        Assert.DoesNotContain("clave", json);
    }

    [Fact]
    public void UnaTransferenciaLlevaTodosSusCamposEnOrden()
    {
        var datos = new TransferenciaRespuesta("00200001", "00200002", 200m,
            7000m, 6800m, 6800m, 7000m, 16, 4);

        string json = RespuestasHttp.De(CuentaMapeador.ARespuestaTransferencia(Resultado.Exito(datos))).Json();

        Assert.Contains("\"cuentaOrigen\":\"00200001\",\"cuentaDestino\":\"00200002\",\"importe\":\"200.00\","
            + "\"saldoAnteriorOrigen\":\"7000.00\",\"saldoNuevoOrigen\":\"6800.00\","
            + "\"saldoAnteriorDestino\":\"6800.00\",\"saldoNuevoDestino\":\"7000.00\","
            + "\"numeroMovimientoOrigen\":\"16\",\"numeroMovimientoDestino\":\"4\"}", json);
    }

    [Fact]
    public void ElEstadoYElHttpSeDecidenPorCategoriaEnCadaCodigo()
    {
        var r = new RespuestaBase();
        r.AplicarEnvoltura("ERROR", "AUTH-001", "Usuario o clave incorrectos");

        Assert.Equal(401, RespuestasHttp.De(r).Http);
    }
}
