using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.ws;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Cuentas, movimientos y conversión del Mashup móvil, con el servicio SOAP simulado.</summary>
public class MashupBancaPruebas
{
    private static MovimientosMashupControlador Movimientos(Mock<IMashupCliente> cliente) =>
        new(MashupSimulado.Servicio(cliente), () => { });

    [Fact]
    public async Task Sin_cuenta_pedida_se_consulta_la_primera()
    {
        var cliente = MashupSimulado.ConCuentas();
        var controlador = Movimientos(cliente);

        await controlador.ConsultarAsync(null);

        Assert.Equal("7", controlador.Cuenta?.Id);
        Assert.True(controlador.PuedeOperar);
        cliente.Verify(c => c.MovimientosAsync("monster", "monster9", "7"));
    }

    [Fact]
    public async Task Una_cuenta_ajena_avisa_que_no_existe()
    {
        var controlador = Movimientos(MashupSimulado.ConCuentas());

        await controlador.ConsultarAsync("99");

        Assert.Null(controlador.Cuenta);
        Assert.Equal(EstadoZona.Error, controlador.Estado);
    }

    [Theory]
    [InlineData(false)]
    [InlineData(true)]
    public async Task Un_deposito_registrado_siempre_deja_su_tarjeta(bool fallaLaRelectura)
    {
        var cliente = MashupSimulado.ConCuentas();
        cliente.Setup(c => c.OperarAsync("monster", "monster9", "7", true, "5"))
            .ReturnsAsync(new OperacionDto("DEPOSITO", "5.00", "10.00", "15.00", "22", "USD"));
        var controlador = Movimientos(cliente);
        await controlador.ConsultarAsync(null);
        if (fallaLaRelectura)
        {
            cliente.Setup(c => c.CuentasAsync("monster", "monster9"))
                .ThrowsAsync(MashupSimulado.Error("RED", "Sin red"));
        }
        controlador.Valor = "5";

        await controlador.RegistrarAsync();

        Assert.Equal("+USD 5.00", controlador.Resultado?.MontoTexto);
        Assert.Equal("", controlador.Valor);
    }

    [Fact]
    public async Task Si_falla_la_tasa_el_saldo_se_muestra_con_el_error()
    {
        var cliente = MashupSimulado.ConCuentas();
        cliente.Setup(c => c.ConvertirCuentaAsync("monster", "monster9", "7", It.IsAny<string>()))
            .ThrowsAsync(MashupSimulado.Error("MSH-004", "Servicio no disponible"));
        var controlador = new ConversionMashupControlador(MashupSimulado.Servicio(cliente), () => { });
        await controlador.CargarAsync();

        await controlador.ConvertirCuentaAsync();

        Assert.Equal("USD 10.00", controlador.Saldo);
        Assert.False(controlador.HayConversion);
        Assert.Equal("Servicio no disponible", controlador.Mensaje);
    }
}
