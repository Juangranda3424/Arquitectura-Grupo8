using ec.edu.monster.controlador;

namespace ec.edu.monster.api;

public class AutenticacionRecurso
{
    private readonly AutenticacionControlador _controlador;

    public AutenticacionRecurso(AutenticacionControlador controlador)
    {
        _controlador = controlador;
    }
    
    public async Task<IResult> Login(HttpRequest peticion)
    {
        var json = CuerpoJson.Leer(await CuerpoPeticion.LeerTexto(peticion));
        return RespuestasHttp.De(AutenticacionMapeador.ARespuestaLogin(
            _controlador.Login(json.Texto("usuario"), json.Texto("clave"))));
    }
}
