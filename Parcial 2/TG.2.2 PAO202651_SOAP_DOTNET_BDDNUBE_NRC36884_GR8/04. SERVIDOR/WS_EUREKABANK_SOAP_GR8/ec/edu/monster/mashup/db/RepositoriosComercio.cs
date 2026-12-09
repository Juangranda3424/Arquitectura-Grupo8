using ec.edu.monster.mashup.modelo;
using Microsoft.EntityFrameworkCore;

namespace ec.edu.monster.mashup.db;

public interface IAgenciaRepositorio
{
    IReadOnlyList<Agencia> ListarActivas();
}

public interface IEstablecimientoRepositorio
{
    /// <summary>Por nombre, con su cuenta receptora.</summary>
    IReadOnlyList<Establecimiento> Listar();
    Establecimiento? BuscarPorId(MashupDbContext contexto, long id);
    bool ExisteRuc(MashupDbContext contexto, string ruc);
    bool ExisteCorreo(MashupDbContext contexto, string correo);
    bool ExisteNumeroCuenta(MashupDbContext contexto, string numero);

    /// <summary>Guarda el comercio junto con su cuenta receptora y su titular.</summary>
    void Guardar(MashupDbContext contexto, Establecimiento comercio);
}

public interface ICodigoQRRepositorio
{
    /// <summary>Activos y sin expirar, del más antiguo al más reciente.</summary>
    IReadOnlyList<CodigoQR> ListarVigentes(DateTime ahora);
    CodigoQR? BuscarVigentePorComercio(MashupDbContext contexto, long idComercio, DateTime ahora);
    CodigoQR? BuscarVigentePorId(long idQR, DateTime ahora);
    CodigoQR? BuscarPorToken(MashupDbContext contexto, string token);
    void Guardar(MashupDbContext contexto, CodigoQR codigo);
}

public interface IPagoRepositorio
{
    Pago? BuscarPorClave(MashupDbContext contexto, string clave);
    void Guardar(MashupDbContext contexto, Pago pago);
    Pago? BuscarPorReferencia(long idCliente, string referencia);

    /// <summary>Del más reciente al más antiguo.</summary>
    IReadOnlyList<Pago> ListarPorCliente(long idCliente);
}

public class AgenciaRepositorio(IDbContextFactory<MashupDbContext> fabrica) : IAgenciaRepositorio
{
    public IReadOnlyList<Agencia> ListarActivas()
    {
        using var contexto = fabrica.CreateDbContext();
        return contexto.Agencias.AsNoTracking().Where(a => a.Estado == Agencia.Activa)
            .OrderBy(a => a.Nombre).ToList();
    }
}

public class EstablecimientoRepositorio(IDbContextFactory<MashupDbContext> fabrica) : IEstablecimientoRepositorio
{
    public IReadOnlyList<Establecimiento> Listar()
    {
        using var contexto = fabrica.CreateDbContext();
        return contexto.Establecimientos.AsNoTracking().Include(e => e.CuentaReceptora)
            .OrderBy(e => e.Nombre).ToList();
    }

    public Establecimiento? BuscarPorId(MashupDbContext contexto, long id) => contexto.Establecimientos.Find(id);

    public bool ExisteRuc(MashupDbContext contexto, string ruc) =>
        contexto.Clientes.Any(c => c.Identificacion == ruc) || contexto.Establecimientos.Any(e => e.Ruc == ruc);

    public bool ExisteCorreo(MashupDbContext contexto, string correo) =>
        contexto.Clientes.Any(c => c.Correo == correo);

    public bool ExisteNumeroCuenta(MashupDbContext contexto, string numero) =>
        contexto.Cuentas.Any(c => c.NumeroCuenta == numero);

    public void Guardar(MashupDbContext contexto, Establecimiento comercio) =>
        contexto.Establecimientos.Add(comercio);
}

public class CodigoQRRepositorio(IDbContextFactory<MashupDbContext> fabrica) : ICodigoQRRepositorio
{
    private static IQueryable<CodigoQR> Vigentes(MashupDbContext contexto, DateTime ahora) =>
        contexto.CodigosQR.Include(q => q.Establecimiento)
            .Where(q => q.Estado == CodigoQR.Activo && (q.FechaExpiracion == null || q.FechaExpiracion > ahora));

    public IReadOnlyList<CodigoQR> ListarVigentes(DateTime ahora)
    {
        using var contexto = fabrica.CreateDbContext();
        return Vigentes(contexto, ahora).AsNoTracking().OrderBy(q => q.IdQR).ToList();
    }

    public CodigoQR? BuscarVigentePorComercio(MashupDbContext contexto, long idComercio, DateTime ahora) =>
        Vigentes(contexto, ahora).Where(q => q.IdEstablecimiento == idComercio)
            .OrderByDescending(q => q.IdQR).FirstOrDefault();

    public CodigoQR? BuscarVigentePorId(long idQR, DateTime ahora)
    {
        using var contexto = fabrica.CreateDbContext();
        return Vigentes(contexto, ahora).AsNoTracking().SingleOrDefault(q => q.IdQR == idQR);
    }

    // No incluye la cuenta receptora: si quedara cargada, la lectura con bloqueo devolvería el saldo anterior.
    public CodigoQR? BuscarPorToken(MashupDbContext contexto, string token) =>
        contexto.CodigosQR.Include(q => q.Establecimiento).SingleOrDefault(q => q.Token == token);

    public void Guardar(MashupDbContext contexto, CodigoQR codigo)
    {
        contexto.CodigosQR.Add(codigo);
        // Se escribe ya, dentro de la transacción, para conocer el identificador generado.
        contexto.SaveChanges();
    }
}

public class PagoRepositorio(IDbContextFactory<MashupDbContext> fabrica) : IPagoRepositorio
{
    private static IQueryable<Pago> ConDetalle(MashupDbContext contexto, long idCliente) =>
        contexto.Pagos.AsNoTracking().Include(p => p.Cliente).Include(p => p.Establecimiento)
            .Include(p => p.CuentaOrigen).Where(p => p.IdCliente == idCliente);

    public Pago? BuscarPorClave(MashupDbContext contexto, string clave) =>
        contexto.Pagos.AsNoTracking().SingleOrDefault(p => p.ClaveIdempotencia == clave);

    public void Guardar(MashupDbContext contexto, Pago pago) => contexto.Pagos.Add(pago);

    public Pago? BuscarPorReferencia(long idCliente, string referencia)
    {
        using var contexto = fabrica.CreateDbContext();
        return ConDetalle(contexto, idCliente).SingleOrDefault(p => p.Referencia == referencia);
    }

    public IReadOnlyList<Pago> ListarPorCliente(long idCliente)
    {
        using var contexto = fabrica.CreateDbContext();
        return ConDetalle(contexto, idCliente)
            .OrderByDescending(p => p.FechaPago).ThenByDescending(p => p.IdPago).ToList();
    }
}
