using ec.edu.monster.dto;
using ec.edu.monster.excepciones;

namespace ec.edu.monster.api;

public static class CodigoHttp
{
    public const int Ok = 200;

    public static int DeCategoria(CodigoError.CategoriaError categoria) => categoria switch
    {
        CodigoError.CategoriaError.Validacion => 400,
        CodigoError.CategoriaError.NoAutorizado => 401,
        CodigoError.CategoriaError.Prohibido => 403,
        CodigoError.CategoriaError.ServicioExterno => 502,
        CodigoError.CategoriaError.NoEncontrado => 404,
        CodigoError.CategoriaError.MetodoNoPermitido => 405,
        CodigoError.CategoriaError.Conflicto => 409,
        CodigoError.CategoriaError.TipoNoSoportado => 415,
        CodigoError.CategoriaError.OperacionInvalida => 422,
        _ => 500
    };
    
    public static int DeRespuesta(string? estado, string? codigo)
    {
        if (estado == EstadoResultado.OK.ToString())
        {
            return Ok;
        }
        CodigoError? error = CodigoError.Todos.FirstOrDefault(e => e.Codigo == codigo);
        return DeCategoria(error?.Categoria ?? CodigoError.CategoriaError.Tecnico);
    }
}
