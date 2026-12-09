using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.ws;
using ec.edu.monster.ws;
using ec.edu.monster.ws.generado.mashup;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Traducción de las respuestas de ServicioMashup, sin servidor.</summary>
public class MashupClientePruebas
{
    [Fact]
    public void Un_error_del_servidor_se_convierte_en_excepcion_con_su_codigo()
    {
        var respuesta = new RespuestaMashupCuentas { estado = "ERROR", codigo = "PERM-001", mensaje = "No" };

        var error = Assert.Throws<ExcepcionServicio>(() => MashupClienteWS.Exigir(respuesta));

        Assert.Equal("PERM-001", error.Codigo);
        Assert.Equal("No", error.Message);
    }

    [Fact]
    public void Una_respuesta_vacia_es_ilegible() =>
        Assert.True(Assert.Throws<ExcepcionServicio>(() =>
            MashupClienteWS.Exigir<RespuestaMashupCuentas>(null)).RespuestaIlegible);

    [Fact]
    public void Las_cuentas_se_copian_a_los_modelos_propios()
    {
        var respuesta = new RespuestaMashupCuentas
        {
            cuentas = [new MashupCuenta { id = "1", numero = "22", saldo = "5.00", estadoCuenta = "ACTIVA" }]
        };

        var cuenta = Assert.Single(MashupClienteWS.Convertir(respuesta));

        Assert.True(cuenta.Activa);
        Assert.Equal("5.00", cuenta.Saldo);
    }

    [Fact]
    public void La_url_del_mashup_apunta_al_servidor_local() =>
        Assert.Equal("http://localhost:5267/ServicioMashup",
            ConfiguracionServicio.UrlPorDefecto(ConfiguracionServicio.RutaMashup, false, false));
}
