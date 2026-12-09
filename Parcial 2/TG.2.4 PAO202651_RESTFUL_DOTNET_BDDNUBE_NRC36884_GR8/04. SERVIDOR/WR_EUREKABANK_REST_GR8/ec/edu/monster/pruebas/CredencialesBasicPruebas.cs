using System.Text;
using ec.edu.monster.api;
using ec.edu.monster.dto;
using Xunit;

namespace ec.edu.monster.pruebas;

public class CredencialesBasicPruebas
{
    private static string Basic(string texto) => "Basic " + Convert.ToBase64String(Encoding.UTF8.GetBytes(texto));

    [Fact]
    public void LeeUsuarioYClaveDeUnaCabeceraValida()
    {
        CredencialesBasic.Credenciales? c = CredencialesBasic.Leer(Basic("cromero:chicho"));

        Assert.NotNull(c);
        Assert.Equal("cromero", c.Usuario);
        Assert.Equal("chicho", c.Clave);
    }

    [Fact]
    public void LaClaveEsTodoLoQueSigueAlPrimerDosPuntos()
    {
        CredencialesBasic.Credenciales? c = CredencialesBasic.Leer(Basic("cromero:a:b"));

        Assert.Equal("a:b", c!.Clave);
    }

    [Fact]
    public void ElEsquemaNoDistingueMayusculas()
    {
        Assert.NotNull(CredencialesBasic.Leer("basic " + Convert.ToBase64String(Encoding.UTF8.GetBytes("u:c"))));
    }

    [Fact]
    public void UsuarioOClaveVaciosSeEntreganTalCualParaQueLosValideElNucleo()
    {
        CredencialesBasic.Credenciales? c = CredencialesBasic.Leer(Basic(":"));

        Assert.Equal("", c!.Usuario);
        Assert.Equal("", c.Clave);
    }

    [Theory]
    [InlineData(null)]
    [InlineData("")]
    [InlineData("Bearer abc")]
    [InlineData("Basic ")]
    [InlineData("Basic !!!no-es-base64")]
    public void CabeceraAusenteOMalFormadaNoDaCredenciales(string? cabecera)
    {
        Assert.Null(CredencialesBasic.Leer(cabecera));
    }

    [Fact]
    public void Base64SinDosPuntosNoDaCredenciales()
    {
        Assert.Null(CredencialesBasic.Leer(Basic("sinseparador")));
    }

    [Fact]
    public void SinCredencialesNoSeEjecutaLaOperacionYSaleAuth001()
    {
        bool ejecutada = false;

        Resultado<string> r = CredencialesBasic.ConCredenciales<string>(null, _ =>
        {
            ejecutada = true;
            return Resultado.Exito("x");
        });

        Assert.False(ejecutada);
        Assert.Equal(EstadoResultado.ERROR, r.Estado);
        Assert.Equal("AUTH-001", r.Codigo);
        Assert.Equal("Usuario o clave incorrectos", r.Mensaje);
    }

    [Fact]
    public void ConCredencialesSeEjecutaLaOperacionConEllas()
    {
        Resultado<string> r = CredencialesBasic.ConCredenciales(Basic("u:c"),
            c => Resultado.Exito(c.Usuario + "/" + c.Clave));

        Assert.Equal("u/c", r.Datos);
    }
}
