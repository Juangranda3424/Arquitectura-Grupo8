using Microsoft.Data.SqlClient;
using Microsoft.EntityFrameworkCore;

namespace ec.edu.monster.mashup.db;

/// <summary>Otra operación guardó antes un valor que debe ser único.</summary>
public class ExcepcionDuplicado(Exception? causa = null) : Exception("Registro duplicado", causa);

/// <summary>Patrón único de escritura del Mashup: abrir, ejecutar, guardar y confirmar, o revertir.</summary>
public interface ITransaccionalMashup
{
    T Ejecutar<T>(Func<MashupDbContext, T> operacion);
}

public class TransaccionalMashup(IDbContextFactory<MashupDbContext> fabrica) : ITransaccionalMashup
{
    public T Ejecutar<T>(Func<MashupDbContext, T> operacion)
    {
        using MashupDbContext contexto = fabrica.CreateDbContext();
        // Si no se llega a confirmar, al liberar la transacción se revierte.
        using var transaccion = contexto.Database.BeginTransaction();
        T resultado = operacion(contexto);
        try
        {
            contexto.SaveChanges();
        }
        catch (DbUpdateException e) when (EsDuplicado(e))
        {
            throw new ExcepcionDuplicado(e);
        }
        transaccion.Commit();
        return resultado;
    }

    /// <summary>2627 y 2601: violación de una restricción o de un índice único de SQL Server.</summary>
    public static bool EsDuplicado(DbUpdateException e) =>
        e.InnerException is SqlException { Number: 2627 or 2601 };
}
