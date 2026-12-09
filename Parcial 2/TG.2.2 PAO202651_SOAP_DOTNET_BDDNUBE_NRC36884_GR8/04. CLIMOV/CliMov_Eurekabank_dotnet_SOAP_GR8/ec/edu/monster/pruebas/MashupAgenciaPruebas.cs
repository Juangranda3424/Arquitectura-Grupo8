using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.ws;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Agencias del Mashup móvil: lo que se entrega a la página del mapa.</summary>
public class MashupAgenciaPruebas
{
    private readonly Mock<IMashupCliente> _cliente = new();

    private AgenciasMashupControlador Controlador => new(MashupSimulado.Servicio(_cliente), () => { });

    [Fact]
    public async Task Las_agencias_se_entregan_al_mapa_sin_romper_el_literal()
    {
        _cliente.Setup(c => c.AgenciasAsync("monster", "monster9")).ReturnsAsync(
            [new AgenciaDto("1", "A", "</script>'", "d", "c", "p", null, null, null, "-0.1", "-78.4")]);
        var controlador = Controlador;

        await controlador.CargarAsync();

        Assert.StartsWith("if (window.EurekaMapa) { EurekaMapa.cargarAgencias([{\"id\":\"1\"", controlador.Guion);
        Assert.Contains("\"latitud\":\"-0.1\"", controlador.Guion);
        Assert.DoesNotContain("</script>", controlador.Guion);
    }

    [Fact]
    public async Task Un_fallo_se_avisa_dentro_del_mapa()
    {
        _cliente.Setup(c => c.AgenciasAsync("monster", "monster9"))
            .ThrowsAsync(MashupSimulado.Error("MSH-009", "Fallo"));
        var controlador = Controlador;

        await controlador.CargarAsync();

        Assert.Equal("if (window.EurekaMapa) { EurekaMapa.errorAgencias(\"Fallo\"); }", controlador.Guion);
    }
}
