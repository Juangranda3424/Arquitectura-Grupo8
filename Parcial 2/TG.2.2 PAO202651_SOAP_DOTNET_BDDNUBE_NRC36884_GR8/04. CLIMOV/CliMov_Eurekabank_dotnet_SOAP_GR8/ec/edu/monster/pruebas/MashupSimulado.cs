using ec.edu.monster.controlador;
using ec.edu.monster.excepciones;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;
using ec.edu.monster.mashup.servicios;
using ec.edu.monster.mashup.ws;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

/// <summary>Cliente del Mashup simulado y un servicio con la sesión ya abierta.</summary>
internal static class MashupSimulado
{
    public const string Token = "a3f15d8e-9a21-4e72-8d51-3c7f6b2a91d0";

    public static readonly CuentaDto Cuenta = new("7", "22", "AHORROS", "10.00", "USD", "ACTIVA");

    public static MashupServicio Servicio(Mock<IMashupCliente> cliente, string rol = "CLIENTE")
    {
        var sesion = new SesionMashup();
        sesion.Iniciar("monster", "monster9", new UsuarioMashup("4", "Mike", rol));
        return new MashupServicio(cliente.Object, sesion);
    }

    public static Mock<IMashupCliente> ConCuentas()
    {
        var cliente = new Mock<IMashupCliente>();
        cliente.Setup(c => c.CuentasAsync("monster", "monster9")).ReturnsAsync([Cuenta]);
        cliente.Setup(c => c.MovimientosAsync("monster", "monster9", "7")).ReturnsAsync([]);
        return cliente;
    }

    public static ExcepcionServicio Error(string codigo, string mensaje) => new(codigo, mensaje);
}
