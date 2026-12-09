using CoreWCF;
using CoreWCF.Configuration;
using CoreWCF.Description;
using ec.edu.monster.controlador;
using ec.edu.monster.db;
using ec.edu.monster.mashup;
using ec.edu.monster.mashup.ws;
using ec.edu.monster.servicios;
using ec.edu.monster.ws;
using ec.edu.monster.ws.contrato;

var builder = WebApplication.CreateBuilder(args);

// CoreWCF: metadatos (WSDL en <url>?wsdl) anunciando el host con el que se consulta.
builder.Services.AddServiceModelServices().AddServiceModelMetadata();
builder.Services.AddSingleton<IServiceBehavior, UseRequestHeadersForMetadataAddressBehavior>();

// Ensamblado del núcleo. Todo es sin estado: la conexión se abre y se cierra en cada operación.
builder.Services.AddSingleton<AccesoDB>();
builder.Services.AddSingleton<IEmpleadoRepositorio, EmpleadoRepositorioSqlServer>();
builder.Services.AddSingleton<ICuentaRepositorio, CuentaRepositorioSqlServer>();
builder.Services.AddSingleton<IMovimientoRepositorio, MovimientoRepositorioSqlServer>();
builder.Services.AddSingleton<AutenticacionServicio>();
builder.Services.AddSingleton<CuentaServicio>();
builder.Services.AddSingleton<MovimientoServicio>();
builder.Services.AddSingleton<AutenticacionControlador>();
builder.Services.AddSingleton<CuentaControlador>();
builder.Services.AddSingleton<MovimientoControlador>();

// CoreWCF solo construye con parámetros en el constructor los endpoints registrados aquí.
// Instancia por llamada (PerCall): una nueva en cada petición.
builder.Services.AddTransient<AutenticacionWS>();
builder.Services.AddTransient<CuentaWS>();
builder.Services.AddTransient<MovimientoWS>();

// Mashup: módulo independiente de la ventanilla, publicado en un único servicio.
builder.Services.AgregarMashup();

var app = builder.Build();

// Si falta la configuración de la base, el servidor no arranca y dice qué corregir.
app.Services.GetRequiredService<AccesoDB>();

app.UseServiceModel(serviceBuilder =>
{
    serviceBuilder.AddService<AutenticacionWS>();
    serviceBuilder.AddServiceEndpoint<AutenticacionWS, IAutenticacionWS>(
        Enlace(ConvencionSoap.ServicioAutenticacion), "/" + ConvencionSoap.ServicioAutenticacion);

    serviceBuilder.AddService<CuentaWS>();
    serviceBuilder.AddServiceEndpoint<CuentaWS, ICuentaWS>(
        Enlace(ConvencionSoap.ServicioTransaccion), "/" + ConvencionSoap.ServicioTransaccion);

    serviceBuilder.AddService<MovimientoWS>();
    serviceBuilder.AddServiceEndpoint<MovimientoWS, IMovimientoWS>(
        Enlace(ConvencionSoap.ServicioReporte), "/" + ConvencionSoap.ServicioReporte);


    serviceBuilder.AddService<MashupWS>();
    serviceBuilder.AddServiceEndpoint<MashupWS, IMashupWS>(
        Enlace(ConvencionSoap.ServicioMashup), "/" + ConvencionSoap.ServicioMashup);

    app.Services.GetRequiredService<ServiceMetadataBehavior>().HttpGetEnabled = true;
});

app.MapGet("/", () => "Servidor .NET SOAP EurekaBank. WSDL en /ServicioAutenticacion?wsdl, /ServicioTransaccion?wsdl, /ServicioReporte?wsdl y /ServicioMashup?wsdl");

app.Run();

// Sin Name y Namespace el binding sale en tempuri.org (CONVENCION_SOAP.md 3.2, punto 4).
static BasicHttpBinding Enlace(string servicio) =>
    new() { Name = servicio + "PortBinding", Namespace = ConvencionSoap.Tns };
