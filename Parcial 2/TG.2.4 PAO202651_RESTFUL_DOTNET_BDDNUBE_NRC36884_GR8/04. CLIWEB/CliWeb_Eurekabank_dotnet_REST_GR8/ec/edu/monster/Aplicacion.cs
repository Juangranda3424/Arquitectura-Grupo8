using System.Text.Encodings.Web;
using System.Text.Unicode;
using ec.edu.monster.controlador;
using ec.edu.monster.api;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Razor;
using Microsoft.Extensions.DependencyInjection.Extensions;
using Microsoft.Extensions.WebEncoders;

namespace ec.edu.monster;

public static class Aplicacion
{
    public const string CookieSesion = ".CliWeb.Sesion";

    public static WebApplication Construir(string[] args, Action<IServiceCollection>? ajustarServicios = null)
    {
        var builder = WebApplication.CreateBuilder(new WebApplicationOptions
        {
            Args = args,
            ApplicationName = typeof(Aplicacion).Assembly.GetName().Name
        });

        builder.Services.AddControllersWithViews(opciones =>
            {
                // Todo POST exige el token anti-falsificación (los formularios lo incluyen con <ui-formulario>)
                opciones.Filters.Add(new AutoValidateAntiforgeryTokenAttribute());
            })
            // El resultado de una sola lectura (Post/Redirect/Get) vive en la sesión del servidor, no en una cookie
            .AddSessionStateTempDataProvider();

        builder.Services.Configure<WebEncoderOptions>(opciones =>
            opciones.TextEncoderSettings = new TextEncoderSettings(UnicodeRanges.BasicLatin, UnicodeRanges.Latin1Supplement,
                UnicodeRanges.GeneralPunctuation, UnicodeRanges.Arrows));

        builder.Services.Configure<RazorViewEngineOptions>(opciones =>
        {
            opciones.ViewLocationFormats.Clear();
            opciones.ViewLocationFormats.Add("/ec/edu/monster/vista/{0}.cshtml");
        });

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

        builder.Services.AddMemoryCache();
        builder.Services.AddSingleton(_ => AutenticacionClienteApi.Crear());
        builder.Services.AddSingleton(_ => TransaccionClienteApi.Crear());
        builder.Services.AddSingleton(_ => ReporteClienteApi.Crear());
        builder.Services.AddSingleton<ContextosEmpleado>();
        // Mashup: pantallas propias bajo /mashup, con sesión independiente de la ventanilla.
        builder.Services.AddSingleton(_ => MashupClienteApi.Crear());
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

        app.MapControllers().WithStaticAssets();

        return app;
    }
}
