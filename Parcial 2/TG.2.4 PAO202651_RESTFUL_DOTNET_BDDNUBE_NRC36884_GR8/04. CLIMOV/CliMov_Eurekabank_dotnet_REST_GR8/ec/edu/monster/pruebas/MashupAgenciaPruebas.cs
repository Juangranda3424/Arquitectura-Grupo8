using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Agencias del Mashup móvil: lo que se entrega a la página del mapa.</summary>
public class MashupAgenciaPruebas
{
    private static AgenciasMashupControlador Controlador(TransporteFalso transporte)
    {
        var sesion = new SesionMashup();
        sesion.Iniciar("monster", "monster9", new UsuarioMashup("4", "Mike", "CLIENTE"));
        return new AgenciasMashupControlador(new MashupServicio(new MashupClienteApi(transporte), sesion), () => { });
    }

    [Fact]
    public async Task Las_agencias_se_entregan_al_mapa_sin_romper_el_literal()
    {
        var transporte = new TransporteFalso(200, "{\"estado\":\"OK\",\"datos\":[{\"id\":\"1\",\"codigo\":\"A\"," +
            "\"nombre\":\"</script>'\",\"direccion\":\"d\",\"ciudad\":\"c\",\"provincia\":\"p\"," +
            "\"latitud\":\"-0.1\",\"longitud\":\"-78.4\"}]}");
        var controlador = Controlador(transporte);

        await controlador.CargarAsync();

        Assert.Equal("mashup/consultas/agencias", transporte.Ruta);
        Assert.StartsWith("if (window.EurekaMapa) { EurekaMapa.cargarAgencias([{\"id\":\"1\"", controlador.Guion);
        Assert.Contains("\"latitud\":\"-0.1\"", controlador.Guion);
        Assert.DoesNotContain("</script>", controlador.Guion);
    }

    [Fact]
    public async Task Un_fallo_se_avisa_dentro_del_mapa()
    {
        var controlador = Controlador(new TransporteFalso(500,
            "{\"estado\":\"ERROR\",\"codigo\":\"MSH-009\",\"mensaje\":\"Fallo\"}"));

        await controlador.CargarAsync();

        Assert.Equal("if (window.EurekaMapa) { EurekaMapa.errorAgencias(\"Fallo\"); }", controlador.Guion);
    }
}
