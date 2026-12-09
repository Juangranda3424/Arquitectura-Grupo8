using ec.edu.monster.db;
using ec.edu.monster.mashup.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.db;
using ec.edu.monster.mashup.integracion;
using ec.edu.monster.mashup.servicios;
using Microsoft.EntityFrameworkCore;

namespace ec.edu.monster.mashup;

/// <summary>Registro de los componentes del Mashup. Usa la misma cadena de conexión que la ventanilla.</summary>
public static class ModuloMashup
{
    public static IServiceCollection AgregarMashup(this IServiceCollection servicios)
    {
        servicios.AddDbContextFactory<MashupDbContext>((proveedor, opciones) =>
            opciones.UseSqlServer(proveedor.GetRequiredService<AccesoDB>().CadenaConexion));

        servicios.AddSingleton(TimeProvider.System);
        servicios.AddSingleton<ITransaccionalMashup, TransaccionalMashup>();
        servicios.AddSingleton<IUsuarioMashupRepositorio, UsuarioMashupRepositorio>();
        servicios.AddSingleton<IClienteMashupRepositorio, ClienteMashupRepositorio>();
        servicios.AddSingleton<ICuentaMashupRepositorio, CuentaMashupRepositorio>();
        servicios.AddSingleton<IMovimientoMashupRepositorio, MovimientoMashupRepositorio>();

        // El control de intentos vive en memoria: debe ser único en todo el servidor.
        servicios.AddSingleton<ControlIntentos>();
        servicios.AddSingleton<AutenticacionMashupServicio>();
        servicios.AddSingleton<ClienteMashupServicio>();
        servicios.AddSingleton<CuentaMashupServicio>();
        servicios.AddSingleton<IAgenciaRepositorio, AgenciaRepositorio>();
        servicios.AddSingleton<IEstablecimientoRepositorio, EstablecimientoRepositorio>();
        servicios.AddSingleton<ICodigoQRRepositorio, CodigoQRRepositorio>();
        servicios.AddSingleton<IPagoRepositorio, PagoRepositorio>();

        servicios.AddSingleton<IProveedorTasas>(_ => FrankfurterClient.Crear());
        servicios.AddSingleton<GeneradorQR>();
        servicios.AddSingleton<ConversionServicio>();
        servicios.AddSingleton<AgenciaServicio>();
        servicios.AddSingleton<EstablecimientoServicio>();
        servicios.AddSingleton<QRServicio>();
        servicios.AddSingleton<PagoServicio>();
        servicios.AddSingleton<MashupControlador>();

        servicios.AddSingleton<ConsultaMashupRecurso>();
        servicios.AddSingleton<ComercioMashupRecurso>();
        servicios.AddSingleton<PagoMashupRecurso>();

        servicios.AddSingleton<AutenticacionMashupRecurso>();
        servicios.AddSingleton<CuentaMashupRecurso>();
        return servicios;
    }
}
