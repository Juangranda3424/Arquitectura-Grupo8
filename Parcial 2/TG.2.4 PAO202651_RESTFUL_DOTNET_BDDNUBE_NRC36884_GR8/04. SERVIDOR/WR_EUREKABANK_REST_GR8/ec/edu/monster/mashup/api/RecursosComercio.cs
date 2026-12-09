using ec.edu.monster.api;
using ec.edu.monster.mashup.controlador;
using ec.edu.monster.mashup.modelo;

namespace ec.edu.monster.mashup.api;

public class ConsultaMashupRecurso(MashupControlador controlador)
{
    public IResult Conversion(HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, a => controlador.Convertir(a, peticion.Query["cuenta"],
            peticion.Query["importe"], peticion.Query["origen"], peticion.Query["destino"]));

    public IResult Agencias(HttpRequest peticion) => RespuestasMashup.ConAcceso(peticion, controlador.Agencias);
}

public class ComercioMashupRecurso(MashupControlador controlador)
{
    public IResult Comercios(HttpRequest peticion) => RespuestasMashup.ConAcceso(peticion, controlador.Comercios);

    public async Task<IResult> Registrar(HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasMashup.ConAcceso(peticion, a => controlador.RegistrarComercio(a, new SolicitudComercio(
            json.Texto("nombre"), json.Texto("ruc"), json.Texto("direccion"), json.Texto("telefono"),
            json.Texto("correo"))));
    }

    public IResult GenerarQR(string idComercio, HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, a => controlador.GenerarQR(a, idComercio));

    public IResult ObtenerQR(string idQR, HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, a => controlador.ObtenerQR(a, idQR));
}

public class PagoMashupRecurso(MashupControlador controlador)
{
    public IResult Comercio(HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, a => controlador.IdentificarComercio(a, peticion.Query["token"]));

    public async Task<IResult> Pagar(HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasMashup.ConAcceso(peticion, a => controlador.Pagar(a, json.Texto("idCuenta"),
            json.Texto("token"), json.Texto("importe"), json.Texto("clave")));
    }

    public IResult Historial(HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, controlador.HistorialPagos);

    public IResult Comprobante(string referencia, HttpRequest peticion) =>
        RespuestasMashup.ConAcceso(peticion, a => controlador.Comprobante(a, referencia));
}
