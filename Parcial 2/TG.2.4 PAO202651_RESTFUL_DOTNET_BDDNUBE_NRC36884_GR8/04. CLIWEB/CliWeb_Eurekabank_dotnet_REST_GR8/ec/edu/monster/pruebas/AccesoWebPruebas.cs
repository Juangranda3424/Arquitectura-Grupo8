using System.Net;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.ClientesSimulados;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Acceso y menú de punta a punta contra la aplicación arrancada en la prueba (rutas, antiforgery, sesión, filtro, vistas y
/// tag helpers), con los clientes REST simulados. No comprueba el aspecto: eso se mira en un navegador.
/// </summary>
public class AccesoWebPruebas : IAsyncLifetime
{
    private ServidorWeb _servidor = null!;

    public async Task InitializeAsync() => _servidor = await ServidorWeb.IniciarAsync();

    public async Task DisposeAsync() => await _servidor.DisposeAsync();

    // ---------------------------------------------------------------- acceso

    [Fact]
    public async Task La_raiz_lleva_al_login()
    {
        HttpResponseMessage r = await _servidor.NuevoNavegador().Get("/");

        Assert.Equal(HttpStatusCode.Redirect, r.StatusCode);
        Assert.Equal("/login", Navegador.Destino(r));
    }

    [Fact]
    public async Task El_login_se_muestra_en_modo_acceso_con_sus_componentes_y_el_token()
    {
        HttpResponseMessage r = await _servidor.NuevoNavegador().Get("/login");
        string html = await Navegador.Cuerpo(r);

        Assert.Equal(HttpStatusCode.OK, r.StatusCode);
        Assert.Equal("text/html; charset=utf-8", r.Content.Headers.ContentType?.ToString());
        Assert.Contains("<title>Inicio de sesión · EurekaBank</title>", html);
        Assert.Contains("<h1 class=\"encabezado encabezado--aplicacion\">Inicio de sesión</h1>", html);
        Assert.Contains("name=\"usuario\"", html);
        Assert.Contains("type=\"password\"", html);
        Assert.Contains("<button class=\"boton boton--primario\" type=\"submit\">Iniciar sesión</button>", html);
        Assert.Contains("action=\"/login\"", html);
        Assert.Contains("Iniciando sesión…", html);
        Assert.Contains("__RequestVerificationToken", html);
        Assert.Contains("zona-imagen", html);                 // disposición dividida
        Assert.DoesNotContain("pagina--aplicacion", html);
        Assert.True(System.Text.RegularExpressions.Regex.IsMatch(html, @"<link rel=""stylesheet"" href=""/css/estilos[^""]*\.css"""), html[..Math.Min(1200, html.Length)]);
        Assert.Matches(@"<script src=""/js/app[^""]*\.js""", html);
        Assert.DoesNotContain("bootstrap", html, StringComparison.OrdinalIgnoreCase);
        Assert.DoesNotContain("<ui-", html);                  // ningún tag helper quedó sin resolver
    }

    [Fact]
    public async Task Un_POST_sin_token_anti_falsificacion_se_rechaza()
    {
        HttpResponseMessage r = await _servidor.NuevoNavegador().PostSinToken("/login", ("usuario", UsuarioUno), ("clave", ClaveUno));

        Assert.Equal(HttpStatusCode.BadRequest, r.StatusCode);
        _servidor.Clientes.Autenticacion.Verify(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task Con_el_usuario_vacio_no_llama_al_servidor_y_marca_el_campo()
    {
        Navegador navegador = _servidor.NuevoNavegador();

        string html = await Navegador.Cuerpo(await navegador.IniciarSesion("", ClaveUno));

        Assert.Contains("El campo usuario es obligatorio", html);
        Assert.Contains("class=\"campo campo--error\"", html);
        Assert.DoesNotContain(ClaveUno, html);
        _servidor.Clientes.Autenticacion.Verify(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task Con_la_clave_vacia_conserva_el_usuario_e_informa_la_clave()
    {
        string html = await Navegador.Cuerpo(await _servidor.NuevoNavegador().IniciarSesion(UsuarioUno, ""));

        Assert.Contains("El campo clave es obligatorio", html);
        Assert.Contains($"value=\"{UsuarioUno}\"", html);
        _servidor.Clientes.Autenticacion.Verify(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>()), Times.Never);
    }

    [Fact]
    public async Task Una_credencial_invalida_muestra_el_mensaje_sin_codigo_conserva_el_usuario_y_nunca_devuelve_la_clave()
    {
        HttpResponseMessage r = await _servidor.NuevoNavegador().IniciarSesion(UsuarioUno, "mala-clave-9");
        string html = await Navegador.Cuerpo(r);

        Assert.Equal(HttpStatusCode.OK, r.StatusCode);
        Assert.Contains("Credenciales inválidas", html);
        Assert.DoesNotContain("AUTH-001", html);
        Assert.Contains($"value=\"{UsuarioUno}\"", html);
        Assert.DoesNotContain("mala-clave-9", html);
    }

    [Fact]
    public async Task Un_fallo_inesperado_del_servicio_muestra_el_mensaje_generico_sin_traza()
    {
        _servidor.Clientes.Autenticacion.Setup(c => c.LoginAsync(It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new InvalidOperationException("detalle interno"));

        string html = await Navegador.Cuerpo(await _servidor.NuevoNavegador().IniciarSesion(UsuarioUno, ClaveUno));

        Assert.Contains("Ocurrió un error inesperado, intente nuevamente", html);
        Assert.DoesNotContain("detalle interno", html);
    }

    [Fact]
    public async Task El_login_correcto_lleva_al_menu_y_ninguna_cookie_lleva_las_credenciales()
    {
        Navegador navegador = _servidor.NuevoNavegador();

        HttpResponseMessage r = await navegador.IniciarSesion(UsuarioUno, ClaveUno);

        Assert.Equal(HttpStatusCode.Redirect, r.StatusCode);
        Assert.Equal("/menu", Navegador.Destino(r));
        string cookies = string.Join(";", r.Headers.TryGetValues("Set-Cookie", out var valores) ? valores : []);
        Assert.Contains(".CliWeb.Sesion=", cookies);
        Assert.DoesNotContain(ClaveUno, cookies);
        Assert.DoesNotContain(UsuarioUno, cookies);
        _servidor.Clientes.Autenticacion.Verify(c => c.LoginAsync(UsuarioUno, ClaveUno), Times.Once);
    }

    [Fact]
    public async Task Con_sesion_iniciada_el_login_lleva_al_menu()
    {
        Navegador navegador = _servidor.NuevoNavegador();
        await navegador.IniciarSesion(UsuarioUno, ClaveUno);

        HttpResponseMessage r = await navegador.Get("/login");

        Assert.Equal("/menu", Navegador.Destino(r));
    }

    // ---------------------------------------------------------------- menú

    [Fact]
    public async Task El_menu_saluda_al_empleado_en_modo_aplicacion_con_sus_cuatro_operaciones()
    {
        Navegador navegador = _servidor.NuevoNavegador();
        await navegador.IniciarSesion(UsuarioUno, ClaveUno);

        HttpResponseMessage r = await navegador.Get("/menu");
        string html = await Navegador.Cuerpo(r);

        Assert.Equal(HttpStatusCode.OK, r.StatusCode);
        Assert.Contains("<title>Menú principal · EurekaBank</title>", html);
        Assert.Contains("<h1 class=\"encabezado encabezado--plano\">¡Hola de nuevo Carlos Alberto Romero!</h1>", html);
        Assert.Contains("pagina--aplicacion", html);
        Assert.Contains("contenido--amplio", html);
        Assert.DoesNotContain("zona-imagen", html);
        Assert.Contains("<a class=\"boton boton--primario boton--ancho\" href=\"/deposito\">Depósito</a>", html);
        Assert.Contains("href=\"/retiro\"", html);
        Assert.Contains("href=\"/transferencia\"", html);
        Assert.Contains("href=\"/movimientos\"", html);
        Assert.Contains("action=\"/logout\"", html);
        Assert.Contains("Cerrar sesión", html);
        Assert.DoesNotContain("<ui-", html);
        Assert.Contains("no-store", r.Headers.CacheControl?.ToString());
    }

    [Fact]
    public async Task Sin_sesion_el_menu_redirige_al_login_sin_aviso()
    {
        Navegador navegador = _servidor.NuevoNavegador();

        HttpResponseMessage menu = await navegador.Get("/menu");
        string login = await Navegador.Cuerpo(await navegador.Get("/login"));

        Assert.Equal(HttpStatusCode.Redirect, menu.StatusCode);
        Assert.Equal("/login", Navegador.Destino(menu));
        Assert.DoesNotContain("ya no es válida", login);
    }

    [Fact]
    public async Task Con_la_cookie_de_una_sesion_vencida_el_login_avisa_una_sola_vez()
    {
        Navegador navegador = _servidor.NuevoNavegador();
        navegador.Cookies.Add(navegador.Direccion, new Cookie(Aplicacion.CookieSesion, "sesion-que-ya-no-existe"));

        HttpResponseMessage menu = await navegador.Get("/menu");
        string primero = await Navegador.Cuerpo(await navegador.Get("/login"));
        string segundo = await Navegador.Cuerpo(await navegador.Get("/login"));

        Assert.Equal("/login", Navegador.Destino(menu));
        Assert.Contains("Su sesión ya no es válida, inicie sesión nuevamente", primero);
        Assert.DoesNotContain("ya no es válida", segundo);
    }

    // ---------------------------------------------------------------- cerrar sesión

    [Fact]
    public async Task Cerrar_sesion_vuelve_al_login_sin_mensaje_y_las_pantallas_dejan_de_verse()
    {
        Navegador navegador = _servidor.NuevoNavegador();
        await navegador.IniciarSesion(UsuarioUno, ClaveUno);

        HttpResponseMessage salida = await navegador.Enviar("/menu", "/logout");
        HttpResponseMessage menu = await navegador.Get("/menu");
        string login = await Navegador.Cuerpo(await navegador.Get("/login"));

        Assert.Equal(HttpStatusCode.Redirect, salida.StatusCode);
        Assert.Equal("/login", Navegador.Destino(salida));
        Assert.Equal("/login", Navegador.Destino(menu));
        Assert.DoesNotContain("ya no es válida", login);
        Assert.DoesNotContain("Sesión cerrada", login);
        Assert.Contains("Inicio de sesión", login);
    }

    [Fact]
    public async Task Un_GET_a_logout_solo_lleva_al_login()
    {
        Navegador navegador = _servidor.NuevoNavegador();
        await navegador.IniciarSesion(UsuarioUno, ClaveUno);

        HttpResponseMessage r = await navegador.Get("/logout");

        Assert.Equal("/login", Navegador.Destino(r));
        Assert.Equal(HttpStatusCode.OK, (await navegador.Get("/menu")).StatusCode);   // la sesión sigue activa
    }

    // ---------------------------------------------------------------- varios empleados

    [Fact]
    public async Task Dos_empleados_a_la_vez_operan_cada_uno_con_su_propia_sesion()
    {
        Navegador uno = _servidor.NuevoNavegador();
        Navegador dos = _servidor.NuevoNavegador();

        await uno.IniciarSesion(UsuarioUno, ClaveUno);
        await dos.IniciarSesion(UsuarioDos, ClaveDos);
        string menuUno = await Navegador.Cuerpo(await uno.Get("/menu"));
        string menuDos = await Navegador.Cuerpo(await dos.Get("/menu"));

        Assert.Contains("¡Hola de nuevo Carlos Alberto Romero!", menuUno);
        Assert.DoesNotContain("Juan Pérez", menuUno);     // el pie nombra a Juan Granda (integrante)
        Assert.Contains("¡Hola de nuevo Juan Pérez!", menuDos);
        Assert.DoesNotContain("Carlos", menuDos);

        // Cerrar la sesión de uno no toca la del otro
        await uno.Enviar("/menu", "/logout");
        Assert.Equal("/login", Navegador.Destino(await uno.Get("/menu")));
        Assert.Equal(HttpStatusCode.OK, (await dos.Get("/menu")).StatusCode);
    }

    // ---------------------------------------------------------------- recursos y errores

    [Fact]
    public async Task Los_recursos_estaticos_se_sirven()
    {
        Navegador navegador = _servidor.NuevoNavegador();

        HttpResponseMessage css = await navegador.Get("/css/estilos.css");
        HttpResponseMessage js = await navegador.Get("/js/app.js");
        HttpResponseMessage imagen = await navegador.Get("/mashup/img/iconos.svg");

        Assert.Equal(HttpStatusCode.OK, css.StatusCode);
        Assert.Equal("text/css", css.Content.Headers.ContentType?.MediaType);
        Assert.Equal(HttpStatusCode.OK, js.StatusCode);
        Assert.Equal(HttpStatusCode.OK, imagen.StatusCode);
        Assert.Equal("image/svg+xml", imagen.Content.Headers.ContentType?.MediaType);
    }

    [Fact]
    public async Task La_pagina_de_error_muestra_el_mensaje_generico()
    {
        string html = await Navegador.Cuerpo(await _servidor.NuevoNavegador().Get("/error"));

        Assert.Contains("Ocurrió un error inesperado, intente nuevamente", html);
        Assert.DoesNotContain("Exception", html);
    }
}
