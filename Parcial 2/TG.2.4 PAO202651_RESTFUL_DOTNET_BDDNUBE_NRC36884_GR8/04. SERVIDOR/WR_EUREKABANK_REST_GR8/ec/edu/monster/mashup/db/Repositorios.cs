using ec.edu.monster.mashup.modelo;
using Microsoft.EntityFrameworkCore;

namespace ec.edu.monster.mashup.db;

public interface IUsuarioMashupRepositorio
{
    /// <summary>El usuario con su cliente, o null.</summary>
    Usuario? BuscarPorUsername(string username);
}

public interface IClienteMashupRepositorio
{
    Cliente? BuscarPorId(long idCliente);
}

public interface ICuentaMashupRepositorio
{
    IReadOnlyList<Cuenta> ListarPorCliente(long idCliente);

    /// <summary>Lee la cuenta bloqueando su fila hasta que termine la transacción.</summary>
    Cuenta? BuscarParaActualizar(MashupDbContext contexto, long idCuenta);
}

public interface IMovimientoMashupRepositorio
{
    /// <summary>Del más reciente al más antiguo.</summary>
    IReadOnlyList<Movimiento> ListarPorCuenta(long idCuenta);

    void Guardar(MashupDbContext contexto, Movimiento movimiento);
}

public class UsuarioMashupRepositorio(IDbContextFactory<MashupDbContext> fabrica) : IUsuarioMashupRepositorio
{
    public Usuario? BuscarPorUsername(string username)
    {
        using var contexto = fabrica.CreateDbContext();
        return contexto.Usuarios.AsNoTracking().Include(u => u.Cliente)
            .SingleOrDefault(u => u.Username == username);
    }
}

public class ClienteMashupRepositorio(IDbContextFactory<MashupDbContext> fabrica) : IClienteMashupRepositorio
{
    public Cliente? BuscarPorId(long idCliente)
    {
        using var contexto = fabrica.CreateDbContext();
        return contexto.Clientes.AsNoTracking().SingleOrDefault(c => c.IdCliente == idCliente);
    }
}

public class CuentaMashupRepositorio(IDbContextFactory<MashupDbContext> fabrica) : ICuentaMashupRepositorio
{
    public IReadOnlyList<Cuenta> ListarPorCliente(long idCliente)
    {
        using var contexto = fabrica.CreateDbContext();
        return contexto.Cuentas.AsNoTracking().Where(c => c.IdCliente == idCliente)
            .OrderBy(c => c.IdCuenta).ToList();
    }

    public Cuenta? BuscarParaActualizar(MashupDbContext contexto, long idCuenta) =>
        contexto.Cuentas
            .FromSql($"SELECT * FROM mash_cuentas WITH (UPDLOCK, ROWLOCK) WHERE id_cuenta = {idCuenta}")
            .AsEnumerable()
            .SingleOrDefault();
}

public class MovimientoMashupRepositorio(IDbContextFactory<MashupDbContext> fabrica) : IMovimientoMashupRepositorio
{
    public IReadOnlyList<Movimiento> ListarPorCuenta(long idCuenta)
    {
        using var contexto = fabrica.CreateDbContext();
        return contexto.Movimientos.AsNoTracking().Where(m => m.IdCuenta == idCuenta)
            .OrderByDescending(m => m.Fecha).ThenByDescending(m => m.IdMovimiento).ToList();
    }

    public void Guardar(MashupDbContext contexto, Movimiento movimiento) => contexto.Movimientos.Add(movimiento);
}
