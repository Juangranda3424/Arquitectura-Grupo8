using System.Text.Encodings.Web;
using System.Text.Unicode;
using ec.edu.monster.controlador;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.ws;
using ec.edu.monster.ws;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Razor;
using Microsoft.Extensions.DependencyInjection.Extensions;
using Microsoft.Extensions.WebEncoders;

namespace ec.edu.monster;

/// <summary>
/// Punto de composición: registra los clientes SOAP de los tres servicios (uno solo por servicio para toda la aplicación),
/// el almacén de contextos por empleado, la sesión del servidor y las convenciones de MVC. Es el equivalente del
/// <c>ContextoWeb</c> de la plantilla Java. <c>Program.cs</c> solo lo arranca; las pruebas lo construyen con otros clientes.
/// </summary>
public static class Aplicacion
{
    /// <summary>
    /// Nombre de la cookie de la sesión del servidor. Lleva solo un identificador opaco: ni las credenciales ni ningún dato
    /// del empleado viajan al navegador.
    /// </summary>
    public const string CookieSesion = ".CliWeb.Sesion";

    /// <param name="ajustarServicios">Cambia lo registrado (las pruebas sustituyen los clientes SOAP por simulados).</param>
    public static WebApplication Construir(string[] args, Action<IServiceCollection>? ajustarServicios = null)
    {
        var builder = WebApplication.CreateBuilder(new WebApplicationOptions
        {
            Args = args,
            // Fijo, sea cual sea el proceso que arranca la aplicación (el servidor de pruebas): MVC descubre así los
            // controladores y las vistas compiladas, y los recursos estáticos buscan su manifiesto
            ApplicationName = typeof(Aplicacion).Assembly.GetName().Name
        });

        builder.Services.AddControllersWithViews(opciones =>
            {
                // Todo POST exige el token anti-falsificación (los formularios lo incluyen con <ui-formulario>)
                opciones.Filters.Add(new AutoValidateAntiforgeryTokenAttribute());
            })
            // El resultado de una sola lectura (Post/Redirect/Get) vive en la sesión del servidor, no en una cookie
            .AddSessionStateTempDataProvider();

        // Tildes, «ñ», «…», «→» y «·» se emiten tal cual (UTF-8) en lugar de entidades HTML; <, >, & y las comillas siguen escapándose
        builder.Services.Configure<WebEncoderOptions>(opciones =>
            opciones.TextEncoderSettings = new TextEncoderSettings(UnicodeRanges.BasicLatin, UnicodeRanges.Latin1Supplement,
                UnicodeRanges.GeneralPunctuation, UnicodeRanges.Arrows));

        // Las vistas viven junto al resto del código (directorios en minúscula), no en Views/: una carpeta plana con las
        // pantallas, el layout y los imports
        builder.Services.Configure<RazorViewEngineOptions>(opciones =>
        {
            opciones.ViewLocationFormats.Clear();
            opciones.ViewLocationFormats.Add("/ec/edu/monster/vista/{0}.cshtml");
        });

        // Sesión del servidor: la cookie lleva un identificador; los datos viven en memoria del servidor. Sin HTTPS en el
        // servidor local, la cookie se envía también por HTTP (SameAsRequest)
        builder.Services.AddDistributedMemoryCache();
        builder.Services.AddSession(opciones =>
        {
            opciones.Cookie.Name = CookieSesion;
            opciones.Cookie.HttpOnly = true;
            opciones.Cookie.IsEssential = true;
            opciones.Cookie.SameSite = SameSiteMode.Lax;
            opciones.Cookie.SecurePolicy = CookieSecurePolicy.SameAsRequest;
            opciones.IdleTimeout = ContextosEmpleado.TiempoInactividad;
        });

        // Los clientes SOAP no tienen estado (un canal por llamada) y crearlos no abre ninguna conexión: la aplicación
        // arranca aunque el servidor SOAP esté apagado. El contexto de cada empleado (Sesion + servicios) sí es por empleado.
        builder.Services.AddMemoryCache();
        builder.Services.AddSingleton(_ => AutenticacionClienteWS.Crear());
        builder.Services.AddSingleton(_ => TransaccionClienteWS.Crear());
        builder.Services.AddSingleton(_ => ReporteClienteWS.Crear());
        builder.Services.AddSingleton<ContextosEmpleado>();
        // Mashup: pantallas propias bajo /mashup, con sesión independiente de la ventanilla.
        builder.Services.AddSingleton(_ => MashupClienteWS.Crear());
        builder.Services.AddSingleton<SesionesMashup>();
        ajustarServicios?.Invoke(builder.Services);

        WebApplication app = builder.Build();

        if (!app.Environment.IsDevelopment())
        {
            app.UseExceptionHandler("/error");
        }
        app.UseRouting();
        app.UseSession();
        app.UseAuthorization();

        app.MapStaticAssets();

        // Las rutas de las pantallas se declaran con atributos en cada controlador (/login, /menu, /deposito…)
        app.MapControllers().WithStaticAssets();

        return app;
    }
}
