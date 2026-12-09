using System.Net;
using ec.edu.monster.dto;
using Moq;
using Xunit;
using static ec.edu.monster.pruebas.ClientesSimulados;
using static ec.edu.monster.pruebas.RespuestasFalsas;

namespace ec.edu.monster.pruebas;

/// <summary>
/// Depósito, retiro, transferencia y consulta de movimientos de punta a punta contra la aplicación arrancada en la prueba
/// (Post/Redirect/Get, resultado de una sola lectura, validación, errores, sesión no válida, envío repetido y dos empleados),
/// con los clientes REST simulados. No comprueba el aspecto: eso se mira en un navegador.
/// </summary>
public class OperacionesWebPruebas : IAsyncLifetime
{
    // El «+» sale escapado (&#x2B;) en el HTML; el navegador lo muestra igual
    private const string Mas = "&#x2B;";

    private ServidorWeb _servidor = null!;

    public async Task InitializeAsync() => _servidor = await ServidorWeb.IniciarAsync();

    public async Task DisposeAsync() => await _servidor.DisposeAsync();

    private async Task<Navegador> Empleado(string usuario = UsuarioUno, string clave = ClaveUno)
    {
        Navegador navegador = _servidor.NuevoNavegador();
        HttpResponseMessage r = await navegador.IniciarSesion(usuario, clave);
        Assert.Equal("/menu", Navegador.Destino(r));
        return navegador;
    }

    /// <summary>Envía el formulario de <paramref name="pagina"/> (que es también su destino) y devuelve la página a la que redirige.</summary>
    private static async Task<string> EnviarYVer(Navegador navegador, string pagina, params (string, string)[] campos)
    {
        HttpResponseMessage r = await navegador.Enviar(pagina, pagina, campos);
        Assert.Equal(HttpStatusCode.Redirect, r.StatusCode);   // Post/Redirect/Get: el POST nunca devuelve la página
        Assert.Equal(pagina, Navegador.Destino(r));
        return await Navegador.Cuerpo(await navegador.Get(pagina));
    }

    // ---------------------------------------------------------------- acceso a las pantallas

    [Theory]
    [InlineData("/deposito")]
    [InlineData("/retiro")]
    [InlineData("/transferencia")]
    [InlineData("/movimientos")]
    public async Task Sin_sesion_cada_pantalla_redirige_al_login(string ruta)
    {
        HttpResponseMessage r = await _servidor.NuevoNavegador().Get(ruta);

        Assert.Equal(HttpStatusCode.Redirect, r.StatusCode);
        Assert.Equal("/login", Navegador.Destino(r));
    }

    [Fact]
    public async Task Sin_sesion_un_POST_a_una_operacion_no_llama_al_servidor()
    {
        Navegador navegador = _servidor.NuevoNavegador();
        await navegador.Get("/login");   // trae el token y la cookie antiforgery

        HttpResponseMessage r = await navegador.Enviar("/login", "/deposito", ("cuenta", "00100001"), ("importe", "10"));

        Assert.Equal("/login", Navegador.Destino(r));
        _servidor.Clientes.Transaccion.VerifyNoOtherCalls();
    }

    // ---------------------------------------------------------------- depósito y retiro

    [Fact]
    public async Task El_deposito_se_muestra_en_modo_aplicacion_con_sus_elementos_en_orden()
    {
        Navegador navegador = await Empleado();

        HttpResponseMessage r = await navegador.Get("/deposito");
        string html = await Navegador.Cuerpo(r);

        Assert.Equal(HttpStatusCode.OK, r.StatusCode);
        Assert.Contains("<title>Depósito · EurekaBank</title>", html);
        Assert.Contains("pagina--aplicacion", html);
        Assert.Contains("contenido--formulario", html);
        Assert.Contains("action=\"/deposito\"", html);
        Assert.Contains("<h1 class=\"encabezado\">Depósito</h1>", html);
        Assert.Contains(">Depositar</button>", html);
        Assert.Contains("data-cancelar=\"\">Cancelar</a>", html);
        Assert.Contains("href=\"/menu\"", html);
        Assert.Contains("Procesando…", html);
        Assert.Contains("inputmode=\"decimal\"", html);
        Assert.DoesNotContain("<ui-", html);
        Assert.DoesNotContain("class=\"tarjetas\"", html);   // sin tarjetas hasta un éxito
        Assert.True(html.IndexOf("Código de cuenta", StringComparison.Ordinal) < html.IndexOf(">Importe<", StringComparison.Ordinal));
        Assert.Contains("no-store", r.Headers.CacheControl?.ToString());
        Assert.Contains("autofocus=\"autofocus\" class=\"campo\" id=\"cuenta\"", html);   // el primer campo lleva el foco
    }

    [Fact]
    public async Task El_retiro_usa_su_titulo_y_su_boton()
    {
        string html = await Navegador.Cuerpo(await (await Empleado()).Get("/retiro"));

        Assert.Contains("<title>Retiro · EurekaBank</title>", html);
        Assert.Contains("action=\"/retiro\"", html);
        Assert.Contains(">Retirar</button>", html);
    }

    [Fact]
    public async Task Un_deposito_exitoso_redirige_y_muestra_la_tarjeta_una_sola_vez_con_los_campos_vacios()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarDepositoAsync("00100001", "200.00", UsuarioUno, ClaveUno))
            .ReturnsAsync(DepositoOk());
        Navegador navegador = await Empleado();

        string html = await EnviarYVer(navegador, "/deposito", ("cuenta", " 00100001 "), ("importe", "200,00"));
        string recargada = await Navegador.Cuerpo(await navegador.Get("/deposito"));   // F5

        Assert.Contains("<div class=\"tarjeta__titulo\">Depósito realizado correctamente</div>", html);
        Assert.Contains($"<div class=\"tarjeta__monto tarjeta__monto--suma\">{Mas}$100.50</div>", html);
        Assert.Contains("<div class=\"tarjeta__variacion\">$6,900.00 → $7,000.50</div>", html);
        Assert.Contains("<div class=\"tarjeta__pie\">Cuenta 00100001 · Mov. #8</div>", html);
        Assert.DoesNotContain("value=\"00100001\"", html);          // los campos quedan vacíos
        Assert.DoesNotContain("value=\"200", html);
        Assert.DoesNotContain("tarjeta__monto", recargada);          // el resultado se lee una sola vez
        _servidor.Clientes.Transaccion.Verify(
            c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()), Times.Once);
    }

    [Fact]
    public async Task Un_retiro_exitoso_muestra_la_tarjeta_con_signo_menos()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarRetiroAsync("00100001", "50", UsuarioUno, ClaveUno))
            .ReturnsAsync(RetiroOk());

        string html = await EnviarYVer(await Empleado(), "/retiro", ("cuenta", "00100001"), ("importe", "50"));

        Assert.Contains("<div class=\"tarjeta__titulo\">Retiro realizado correctamente</div>", html);
        Assert.Contains("<div class=\"tarjeta__monto tarjeta__monto--resta\">-$50.00</div>", html);
        Assert.Contains("$7,000.00 → $6,950.00", html);
    }

    [Fact]
    public async Task Con_la_cuenta_vacia_no_llama_al_servidor_informa_la_cuenta_y_conserva_el_importe()
    {
        string html = await EnviarYVer(await Empleado(), "/deposito", ("cuenta", ""), ("importe", "75.5"));

        Assert.Contains("El campo código de cuenta es obligatorio", html);
        Assert.Contains("class=\"campo campo--error\" id=\"cuenta\"", html);
        Assert.DoesNotContain("campo--error\" id=\"importe\"", html);
        Assert.Contains("value=\"75.5\"", html);
        _servidor.Clientes.Transaccion.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task Con_el_importe_vacio_informa_el_importe_y_conserva_la_cuenta()
    {
        string html = await EnviarYVer(await Empleado(), "/retiro", ("cuenta", "00100001"), ("importe", "  "));

        Assert.Contains("El campo importe es obligatorio", html);
        Assert.Contains("value=\"00100001\"", html);
        _servidor.Clientes.Transaccion.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task Un_error_de_negocio_muestra_su_mensaje_sin_codigo_y_conserva_lo_escrito()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarRetiroAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(Error(new RespuestaRetiroDto(), "SAL-001", "Saldo insuficiente"));

        string html = await EnviarYVer(await Empleado(), "/retiro", ("cuenta", "00100001"), ("importe", "999999"));

        Assert.Contains("Saldo insuficiente", html);
        Assert.DoesNotContain("SAL-001", html);
        Assert.Contains("value=\"00100001\"", html);
        Assert.Contains("value=\"999999\"", html);
        Assert.DoesNotContain("tarjeta__monto", html);
    }

    [Fact]
    public async Task Un_fallo_de_red_muestra_el_mensaje_del_cliente()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new excepciones.ExcepcionServicio(excepciones.ExcepcionServicio.Red, excepciones.ExcepcionServicio.MensajeRed));

        string html = await EnviarYVer(await Empleado(), "/deposito", ("cuenta", "00100001"), ("importe", "10"));

        Assert.Contains("Servidor no disponible, intente más tarde", html);
    }

    [Fact]
    public async Task Una_excepcion_inesperada_muestra_el_mensaje_generico_sin_traza()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new InvalidOperationException("detalle interno"));

        string html = await EnviarYVer(await Empleado(), "/deposito", ("cuenta", "00100001"), ("importe", "10"));

        Assert.Contains("Ocurrió un error inesperado, intente nuevamente", html);
        Assert.DoesNotContain("detalle interno", html);
    }

    [Fact]
    public async Task AUTH_001_durante_una_operacion_cierra_la_sesion_y_vuelve_al_login_con_el_aviso()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(Error(new RespuestaDepositoDto(), "AUTH-001", "Credenciales inválidas"));
        Navegador navegador = await Empleado();

        HttpResponseMessage r = await navegador.Enviar("/deposito", "/deposito", ("cuenta", "00100001"), ("importe", "10"));
        string login = await Navegador.Cuerpo(await navegador.Get("/login"));
        HttpResponseMessage menu = await navegador.Get("/menu");

        Assert.Equal("/login", Navegador.Destino(r));
        Assert.Contains("Su sesión ya no es válida, inicie sesión nuevamente", login);
        Assert.DoesNotContain("Credenciales inválidas", login);
        Assert.Equal("/login", Navegador.Destino(menu));
    }

    [Fact]
    public async Task Un_envio_repetido_mientras_el_anterior_sigue_en_curso_se_descarta()
    {
        var iniciada = new TaskCompletionSource();
        var liberar = new TaskCompletionSource();
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .Returns(async () =>
            {
                iniciada.SetResult();
                await liberar.Task;
                return DepositoOk();
            });
        Navegador navegador = await Empleado();

        Task<HttpResponseMessage> primero = navegador.Enviar("/deposito", "/deposito", ("cuenta", "00100001"), ("importe", "10"));
        await iniciada.Task.WaitAsync(TimeSpan.FromSeconds(10));
        HttpResponseMessage segundo = await navegador.Enviar("/deposito", "/deposito", ("cuenta", "00100001"), ("importe", "10"));
        liberar.SetResult();
        HttpResponseMessage resultado = await primero;

        Assert.Equal("/deposito", Navegador.Destino(segundo));
        Assert.Equal("/deposito", Navegador.Destino(resultado));
        _servidor.Clientes.Transaccion.Verify(
            c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()), Times.Once);
    }

    [Fact]
    public async Task Un_POST_sin_token_anti_falsificacion_se_rechaza()
    {
        Navegador navegador = await Empleado();

        HttpResponseMessage r = await navegador.PostSinToken("/deposito", ("cuenta", "00100001"), ("importe", "10"));

        Assert.Equal(HttpStatusCode.BadRequest, r.StatusCode);
        _servidor.Clientes.Transaccion.VerifyNoOtherCalls();
    }

    // ---------------------------------------------------------------- transferencia

    [Fact]
    public async Task La_transferencia_se_muestra_con_los_campos_en_fila_y_el_importe_centrado()
    {
        string html = await Navegador.Cuerpo(await (await Empleado()).Get("/transferencia"));

        Assert.Contains("<title>Transferencia · EurekaBank</title>", html);
        Assert.Contains("contenido--amplio", html);
        Assert.Contains("<div class=\"fila-campos\">", html);
        Assert.Contains("for=\"origen\">Cuenta de origen</label>", html);
        Assert.Contains("for=\"destino\">Cuenta de destino</label>", html);
        Assert.Contains("<div class=\"campo-centrado\"><label class=\"etiqueta\" for=\"importe\">Importe</label>", html);
        Assert.Contains(">Transferir</button>", html);
        Assert.True(html.IndexOf("id=\"origen\"", StringComparison.Ordinal) < html.IndexOf("id=\"destino\"", StringComparison.Ordinal));
        Assert.True(html.IndexOf("id=\"destino\"", StringComparison.Ordinal) < html.IndexOf("id=\"importe\"", StringComparison.Ordinal));
        Assert.DoesNotContain("<ui-", html);
    }

    [Fact]
    public async Task Una_transferencia_exitosa_muestra_el_exito_y_las_dos_tarjetas_con_los_campos_vacios()
    {
        _servidor.Clientes.Transaccion
            .Setup(c => c.RealizarTransferenciaAsync("00200001", "00200002", "200.00", UsuarioUno, ClaveUno))
            .ReturnsAsync(TransferenciaOk());
        Navegador navegador = await Empleado();

        string html = await EnviarYVer(navegador, "/transferencia", ("origen", "00200001"), ("destino", "00200002"), ("importe", "200,00"));
        string recargada = await Navegador.Cuerpo(await navegador.Get("/transferencia"));

        Assert.Contains("<div class=\"mensaje mensaje--exito\" role=\"status\">Transferencia realizada correctamente</div>", html);
        Assert.Contains("<div class=\"tarjeta__titulo\">Cuenta de origen</div>", html);
        Assert.Contains("<div class=\"tarjeta__monto tarjeta__monto--resta\">-$200.00</div>", html);
        Assert.Contains("$7,000.00 → $6,800.00", html);
        Assert.Contains("Cuenta 00200001 · Mov. #16", html);
        Assert.Contains("<div class=\"tarjeta__titulo\">Cuenta de destino</div>", html);
        Assert.Contains($"<div class=\"tarjeta__monto tarjeta__monto--suma\">{Mas}$200.00</div>", html);
        Assert.Contains("$6,800.00 → $7,000.00", html);
        Assert.Contains("Cuenta 00200002 · Mov. #4", html);
        Assert.True(html.IndexOf("Cuenta de origen</div>", StringComparison.Ordinal) < html.IndexOf("Cuenta de destino</div>", StringComparison.Ordinal));
        Assert.DoesNotContain("value=\"00200001\"", html);
        Assert.DoesNotContain("mensaje--exito", recargada);
        Assert.DoesNotContain("tarjeta__monto", recargada);
    }

    [Theory]
    [InlineData("", "d", "1", "El campo cuenta de origen es obligatorio", "origen")]
    [InlineData("o", "", "1", "El campo cuenta de destino es obligatorio", "destino")]
    [InlineData("o", "d", "", "El campo importe es obligatorio", "importe")]
    public async Task La_transferencia_informa_el_primer_campo_vacio_en_el_orden_de_la_pantalla_y_conserva_lo_escrito(
        string origen, string destino, string importe, string mensaje, string marcado)
    {
        string html = await EnviarYVer(await Empleado(), "/transferencia", ("origen", origen), ("destino", destino), ("importe", importe));

        Assert.Contains(mensaje, html);
        Assert.Contains($"class=\"campo campo--error\" id=\"{marcado}\"", html);
        if (destino.Length > 0) Assert.Contains("value=\"d\"", html);
        _servidor.Clientes.Transaccion.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task Un_error_de_negocio_en_la_transferencia_conserva_lo_escrito_y_no_muestra_tarjetas()
    {
        _servidor.Clientes.Transaccion
            .Setup(c => c.RealizarTransferenciaAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(Error(new RespuestaTransferenciaDto(), "CTA-001", "La cuenta no existe"));

        string html = await EnviarYVer(await Empleado(), "/transferencia", ("origen", "00200001"), ("destino", "99999999"), ("importe", "10"));

        Assert.Contains("La cuenta no existe", html);
        Assert.DoesNotContain("CTA-001", html);
        Assert.Contains("value=\"99999999\"", html);
        Assert.DoesNotContain("tarjeta__monto", html);
    }

    [Fact]
    public async Task AUTH_001_en_la_transferencia_vuelve_al_login_con_el_aviso()
    {
        _servidor.Clientes.Transaccion
            .Setup(c => c.RealizarTransferenciaAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(Error(new RespuestaTransferenciaDto(), "AUTH-001", "Credenciales inválidas"));
        Navegador navegador = await Empleado();

        HttpResponseMessage r = await navegador.Enviar("/transferencia", "/transferencia", ("origen", "a"), ("destino", "b"), ("importe", "1"));

        Assert.Equal("/login", Navegador.Destino(r));
        Assert.Contains("Su sesión ya no es válida", await Navegador.Cuerpo(await navegador.Get("/login")));
    }

    // ---------------------------------------------------------------- movimientos

    [Fact]
    public async Task Los_movimientos_se_muestran_a_todo_el_ancho_con_el_formulario_y_sin_tabla()
    {
        string html = await Navegador.Cuerpo(await (await Empleado()).Get("/movimientos"));

        Assert.Contains("<title>Consultar movimientos · EurekaBank</title>", html);
        Assert.Contains("contenido--completo", html);
        Assert.Contains("<div class=\"campo-con-acciones\">", html);
        Assert.Contains(">Consultar</button>", html);
        Assert.Contains("Consultando…", html);
        Assert.DoesNotContain("<table", html);
        Assert.DoesNotContain("<ui-", html);
    }

    [Fact]
    public async Task Consultar_devuelve_la_pagina_directamente_con_la_tabla_en_el_orden_y_formato_del_servidor()
    {
        _servidor.Clientes.Reporte.Setup(c => c.ObtenerMovimientosAsync("00200001", UsuarioUno, ClaveUno)).ReturnsAsync(Respuesta(
            Movimiento("3", "2026-10-26", "Retiro", "SALIDA", "50.00", null),
            Movimiento("2", "2026-10-26", "Depósito", "INGRESO", "1100.5", null)));
        Navegador navegador = await Empleado();

        HttpResponseMessage r = await navegador.Enviar("/movimientos", "/movimientos", ("cuenta", "00200001"));
        string html = await Navegador.Cuerpo(r);

        Assert.Equal(HttpStatusCode.OK, r.StatusCode);   // no cambia saldos: sin Post/Redirect/Get
        Assert.Contains("<strong>Movimientos de la cuenta 00200001</strong><span>2 movimiento(s)</span>", html);
        Assert.Contains("<th class=\"num\" scope=\"col\">N.º</th><th scope=\"col\">Fecha</th><th scope=\"col\">Tipo</th>" +
                        "<th scope=\"col\">Acción</th><th class=\"num\" scope=\"col\">Importe</th><th scope=\"col\">Empleado</th>", html);
        Assert.Contains("<tr><td class=\"num\">3</td><td>26/10/2026</td><td>Retiro</td><td>Salida</td><td class=\"num\">$50.00</td><td>Romero Carlos Alberto</td></tr>", html);
        Assert.Contains("<tr><td class=\"num\">2</td><td>26/10/2026</td><td>Depósito</td><td>Ingreso</td><td class=\"num\">$1,100.50</td>", html);
        Assert.True(html.IndexOf("<td class=\"num\">3</td>", StringComparison.Ordinal) < html.IndexOf("<td class=\"num\">2</td>", StringComparison.Ordinal));
        Assert.DoesNotContain("Cuenta de referencia", html);   // la columna solo existe si algún movimiento la tiene
        Assert.Contains("value=\"00200001\"", html);
        Assert.DoesNotContain("<ui-", html);
    }

    [Fact]
    public async Task La_columna_de_referencia_aparece_solo_si_algun_movimiento_la_tiene()
    {
        _servidor.Clientes.Reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(Respuesta(
            Movimiento("1", "2026-10-26", "Transferencia", "SALIDA", "10", "00200002"),
            Movimiento("2", "2026-10-26", "Depósito", "INGRESO", "10", null)));

        string html = await Navegador.Cuerpo(await (await Empleado()).Enviar("/movimientos", "/movimientos", ("cuenta", "00200001")));

        Assert.Contains("<th scope=\"col\">Cuenta de referencia</th>", html);
        Assert.Contains("<td>00200002</td></tr>", html);
        Assert.Contains("<td></td></tr>", html);   // la fila sin referencia queda con la celda vacía
    }

    [Fact]
    public async Task Una_cuenta_sin_movimientos_se_informa_sin_tabla_y_no_es_un_error()
    {
        _servidor.Clientes.Reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>())).ReturnsAsync(Respuesta());

        string html = await Navegador.Cuerpo(await (await Empleado()).Enviar("/movimientos", "/movimientos", ("cuenta", "00300001")));

        Assert.Contains("<div class=\"mensaje mensaje--exito\" role=\"status\">La cuenta no tiene movimientos.</div>", html);
        Assert.DoesNotContain("<table", html);
    }

    [Fact]
    public async Task Consultar_con_la_cuenta_vacia_no_llama_al_servidor_y_marca_el_campo()
    {
        string html = await Navegador.Cuerpo(await (await Empleado()).Enviar("/movimientos", "/movimientos", ("cuenta", " ")));

        Assert.Contains("El campo código de cuenta es obligatorio", html);
        Assert.Contains("campo--error", html);
        _servidor.Clientes.Reporte.VerifyNoOtherCalls();
    }

    [Fact]
    public async Task Un_error_de_negocio_al_consultar_muestra_el_mensaje_sin_tabla_y_conserva_la_cuenta()
    {
        _servidor.Clientes.Reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(Error(new RespuestaMovimientosDto(), "CTA-001", "La cuenta no existe"));

        string html = await Navegador.Cuerpo(await (await Empleado()).Enviar("/movimientos", "/movimientos", ("cuenta", "99999999")));

        Assert.Contains("La cuenta no existe", html);
        Assert.DoesNotContain("CTA-001", html);
        Assert.Contains("value=\"99999999\"", html);
        Assert.DoesNotContain("<table", html);
    }

    [Fact]
    public async Task AUTH_001_al_consultar_vuelve_al_login_con_el_aviso()
    {
        _servidor.Clientes.Reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(Error(new RespuestaMovimientosDto(), "AUTH-001", "Credenciales inválidas"));
        Navegador navegador = await Empleado();

        HttpResponseMessage r = await navegador.Enviar("/movimientos", "/movimientos", ("cuenta", "00200001"));

        Assert.Equal("/login", Navegador.Destino(r));
        Assert.Contains("Su sesión ya no es válida", await Navegador.Cuerpo(await navegador.Get("/login")));
    }

    [Fact]
    public async Task Una_excepcion_inesperada_al_consultar_muestra_el_mensaje_generico()
    {
        _servidor.Clientes.Reporte.Setup(c => c.ObtenerMovimientosAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ThrowsAsync(new InvalidOperationException("detalle interno"));

        string html = await Navegador.Cuerpo(await (await Empleado()).Enviar("/movimientos", "/movimientos", ("cuenta", "00200001")));

        Assert.Contains("Ocurrió un error inesperado, intente nuevamente", html);
        Assert.DoesNotContain("detalle interno", html);
    }

    // ---------------------------------------------------------------- varios empleados

    [Fact]
    public async Task Cada_empleado_opera_con_sus_propias_credenciales_y_ve_solo_su_resultado()
    {
        _servidor.Clientes.Transaccion.Setup(c => c.RealizarDepositoAsync(It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>(), It.IsAny<string>()))
            .ReturnsAsync(DepositoOk());
        Navegador uno = await Empleado(UsuarioUno, ClaveUno);
        Navegador dos = await Empleado(UsuarioDos, ClaveDos);

        string deUno = await EnviarYVer(uno, "/deposito", ("cuenta", "00100001"), ("importe", "10"));
        string deDos = await Navegador.Cuerpo(await dos.Get("/deposito"));

        Assert.Contains("tarjeta__monto", deUno);
        Assert.DoesNotContain("tarjeta__monto", deDos);   // el resultado de uno no llega al otro
        await EnviarYVer(dos, "/deposito", ("cuenta", "00100001"), ("importe", "20"));
        _servidor.Clientes.Transaccion.Verify(c => c.RealizarDepositoAsync("00100001", "10", UsuarioUno, ClaveUno), Times.Once);
        _servidor.Clientes.Transaccion.Verify(c => c.RealizarDepositoAsync("00100001", "20", UsuarioDos, ClaveDos), Times.Once);
    }

    private static RespuestaMovimientosDto Respuesta(params MovimientoDetalleDto[] movimientos)
    {
        var r = Ok(new RespuestaMovimientosDto());
        r.Movimientos.AddRange(movimientos);
        return r;
    }
}
