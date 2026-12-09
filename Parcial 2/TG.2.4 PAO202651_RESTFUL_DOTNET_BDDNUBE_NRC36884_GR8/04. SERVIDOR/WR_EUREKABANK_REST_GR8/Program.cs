using ec.edu.monster.api;
using ec.edu.monster.controlador;
using ec.edu.monster.db;
using ec.edu.monster.mashup;
using ec.edu.monster.mashup.api;
using ec.edu.monster.servicios;

var builder = WebApplication.CreateBuilder(args);

// Ensamblado del núcleo (igual que en .NET SOAP). Todo es sin estado: la conexión se abre y se cierra en cada operación.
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

// Capa api: recursos sin estado.
builder.Services.AddSingleton<AutenticacionRecurso>();
builder.Services.AddSingleton<CuentaRecurso>();

// Mashup: módulo independiente de la ventanilla.
builder.Services.AgregarMashup();

var app = builder.Build();

// Si falta la configuración de la base, el servidor no arranca y dice qué corregir.
app.Services.GetRequiredService<AccesoDB>();

// Primero en la canalización: toda excepción o respuesta vacía del framework sale con la envoltura (R6).
app.UseMiddleware<ManejadorErrores>();
Rutas.Mapear(app);
RutasMashup.Mapear(app);

app.Run();
