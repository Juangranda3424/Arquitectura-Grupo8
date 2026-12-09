using System.Data.Common;
using ec.edu.monster.modelo;
using Microsoft.Data.SqlClient;

namespace ec.edu.monster.db;

public class EmpleadoRepositorioSqlServer : IEmpleadoRepositorio
{
    private const string SqlPorUsuario =
        "SELECT e.chr_emplcodigo, e.vch_emplpaterno, e.vch_emplmaterno, e.vch_emplnombre, " +
        "e.vch_emplciudad, e.vch_empldireccion, u.vch_emplusuario, u.vch_emplclave " +
        "FROM usuario u " +
        "INNER JOIN empleado e ON e.chr_emplcodigo = u.chr_emplcodigo " +
        "WHERE u.vch_emplusuario = @usuario";

    public Empleado? BuscarPorCredenciales(DbTransaction transaccion, string usuario, string clave)
    {
        using SqlCommand comando = ComandoSqlServer.Crear(transaccion, SqlPorUsuario);
        comando.Parameters.Add(ComandoSqlServer.Varchar("@usuario", 20, usuario));
        using SqlDataReader lector = comando.ExecuteReader();
        if (!lector.Read())
        {
            return null;
        }
        // La base compara el usuario sin distinguir mayúsculas; la clave se guarda con su hash y se
        // compara aquí, así que sí distingue mayúsculas (el hexadecimal del hash, no).
        string hashGuardado = lector.GetString(lector.GetOrdinal("vch_emplclave"));
        if (!string.Equals(hashGuardado, HashClave.Calcular(clave), StringComparison.OrdinalIgnoreCase))
        {
            return null;
        }
        return Mapear(lector);
    }

    private static Empleado Mapear(SqlDataReader lector)
    {
        int ordinalDireccion = lector.GetOrdinal("vch_empldireccion");
        return new Empleado(
            lector.GetString(lector.GetOrdinal("chr_emplcodigo")),
            lector.GetString(lector.GetOrdinal("vch_emplpaterno")),
            lector.GetString(lector.GetOrdinal("vch_emplmaterno")),
            lector.GetString(lector.GetOrdinal("vch_emplnombre")),
            lector.GetString(lector.GetOrdinal("vch_emplciudad")),
            lector.IsDBNull(ordinalDireccion) ? null : lector.GetString(ordinalDireccion),
            lector.GetString(lector.GetOrdinal("vch_emplusuario")));
    }
}
