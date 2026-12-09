namespace ec.edu.monster.mashup.excepciones;

/// <summary>Clase de un error de negocio; el controlador la traduce a un código del catálogo.</summary>
public enum TipoError
{
    Validacion, Autenticacion, Bloqueo, NoEncontrado, Conflicto, Operacion, ServicioExterno
}

/// <summary>Error de negocio del Mashup: su mensaje es apto para mostrarse al usuario.</summary>
public class ExcepcionNegocio : Exception
{
    public TipoError Tipo { get; }

    public ExcepcionNegocio(string mensaje) : this(TipoError.Operacion, mensaje)
    {
    }

    public ExcepcionNegocio(TipoError tipo, string mensaje) : base(mensaje)
    {
        Tipo = tipo;
    }
}
