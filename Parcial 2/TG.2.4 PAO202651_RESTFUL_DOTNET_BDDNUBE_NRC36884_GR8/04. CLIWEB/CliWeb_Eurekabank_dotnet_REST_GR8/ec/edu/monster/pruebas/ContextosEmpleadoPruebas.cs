using System.Diagnostics.CodeAnalysis;
using ec.edu.monster.controlador;
using ec.edu.monster.api;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Http.Features;
using Microsoft.Extensions.Caching.Memory;
using Moq;
using Xunit;

namespace ec.edu.monster.pruebas;

public class ContextosEmpleadoPruebas
{
    /// <summary>Sesión del servidor en memoria, sin middleware.</summary>
    private sealed class SesionFalsa : ISession
    {
        private readonly Dictionary<string, byte[]> _datos = [];

        public string Id { get; } = Guid.NewGuid().ToString("N");
        public bool IsAvailable => true;
        public IEnumerable<string> Keys => _datos.Keys;
        public void Clear() => _datos.Clear();
        public Task CommitAsync(CancellationToken cancellationToken = default) => Task.CompletedTask;
        public Task LoadAsync(CancellationToken cancellationToken = default) => Task.CompletedTask;
        public void Remove(string key) => _datos.Remove(key);
        public void Set(string key, byte[] value) => _datos[key] = value;
        public bool TryGetValue(string key, [NotNullWhen(true)] out byte[]? value) => _datos.TryGetValue(key, out value);
    }

    private sealed class CaracteristicaSesion : ISessionFeature
    {
        public ISession Session { get; set; } = null!;
    }

    private readonly MemoryCache _cache = new(new MemoryCacheOptions());
    private readonly ContextosEmpleado _contextos;

    public ContextosEmpleadoPruebas()
    {
        _contextos = new ContextosEmpleado(_cache, Mock.Of<IAutenticacionCliente>(), Mock.Of<ITransaccionCliente>(), Mock.Of<IReporteCliente>());
    }

    private static HttpContext NuevaSesionHttp()
    {
        var http = new DefaultHttpContext();
        http.Features.Set<ISessionFeature>(new CaracteristicaSesion { Session = new SesionFalsa() });
        return http;
    }

    private static void Autenticar(ContextoEmpleado contexto, string usuario) =>
        contexto.Sesion.Iniciar(usuario, "clave", "0001", "Nombre", "Paterno", "Materno");

    [Fact]
    public void Dentro_de_una_misma_sesion_siempre_es_el_mismo_contexto()
    {
        HttpContext http = NuevaSesionHttp();

        Assert.Same(_contextos.Obtener(http), _contextos.Obtener(http));
    }

    [Fact]
    public void Cada_sesion_tiene_su_propio_contexto_y_su_propia_sesion_de_empleado()
    {
        HttpContext a = NuevaSesionHttp();
        HttpContext b = NuevaSesionHttp();

        ContextoEmpleado contextoA = _contextos.Obtener(a);
        ContextoEmpleado contextoB = _contextos.Obtener(b);
        Autenticar(contextoA, "cromero");
        Autenticar(contextoB, "jperez");

        Assert.NotSame(contextoA, contextoB);
        Assert.NotSame(contextoA.Sesion, contextoB.Sesion);
        Assert.Equal("cromero", _contextos.Obtener(a).Sesion.Usuario);
        Assert.Equal("jperez", _contextos.Obtener(b).Sesion.Usuario);
    }

    [Fact]
    public void Hay_empleado_solo_con_la_sesion_iniciada_y_no_crea_nada()
    {
        HttpContext http = NuevaSesionHttp();

        Assert.False(_contextos.HayEmpleado(http));
        Assert.Empty(http.Session.Keys);

        Autenticar(_contextos.Obtener(http), "cromero");

        Assert.True(_contextos.HayEmpleado(http));
    }

    [Fact]
    public void Renovar_cambia_el_identificador_y_conserva_el_contexto()
    {
        HttpContext http = NuevaSesionHttp();
        ContextoEmpleado antes = _contextos.Obtener(http);
        Autenticar(antes, "cromero");
        string idAnterior = http.Session.GetString(ContextosEmpleado.ClaveSesion)!;

        _contextos.Renovar(http);

        string idNuevo = http.Session.GetString(ContextosEmpleado.ClaveSesion)!;
        Assert.NotEqual(idAnterior, idNuevo);
        Assert.Same(antes, _contextos.Obtener(http));
        Assert.True(_contextos.HayEmpleado(http));
        Assert.False(_cache.TryGetValue("contexto:" + idAnterior, out _));   // el identificador anterior ya no sirve
    }

    [Fact]
    public void Cerrar_descarta_el_contexto_y_limpia_la_sesion_del_servidor()
    {
        HttpContext http = NuevaSesionHttp();
        ContextoEmpleado contexto = _contextos.Obtener(http);
        Autenticar(contexto, "cromero");

        _contextos.Cerrar(http);

        Assert.False(_contextos.HayEmpleado(http));
        Assert.Empty(http.Session.Keys);
        Assert.NotSame(contexto, _contextos.Obtener(http));
    }

    [Fact]
    public void Si_el_contexto_expiro_la_sesion_ya_no_tiene_empleado_y_se_crea_uno_nuevo()
    {
        HttpContext http = NuevaSesionHttp();
        ContextoEmpleado contexto = _contextos.Obtener(http);
        Autenticar(contexto, "cromero");
        _cache.Remove("contexto:" + http.Session.GetString(ContextosEmpleado.ClaveSesion));

        Assert.False(_contextos.HayEmpleado(http));
        ContextoEmpleado nuevo = _contextos.Obtener(http);
        Assert.NotSame(contexto, nuevo);
        Assert.False(nuevo.Sesion.EstaActiva);
    }

    [Fact]
    public void Una_operacion_en_curso_descarta_un_envio_repetido_hasta_que_termina()
    {
        ContextoEmpleado contexto = _contextos.Obtener(NuevaSesionHttp());

        Assert.True(contexto.IniciarOperacion());
        Assert.False(contexto.IniciarOperacion());

        contexto.TerminarOperacion();

        Assert.True(contexto.IniciarOperacion());
    }
}
