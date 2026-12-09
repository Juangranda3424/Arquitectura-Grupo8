using ec.edu.monster.db;
using Xunit;

namespace ec.edu.monster.pruebas;

public class HashClavePruebas
{
    [Fact]
    public void ElHashEsSha1EnHexadecimalMinuscula()
    {
        Assert.Equal("a9993e364706816aba3e25717850c26c9cd0d89d", HashClave.Calcular("abc"));
    }

    [Fact]
    public void CoincideConElValorQueGuardaLaBase()
    {
        // Mismo valor que SHA() de MySQL y que HASHBYTES('SHA1', ...) de SQL Server (este en mayúscula).
        Assert.Equal("1c0108a5c6cda33ab8dca984c29c7fe86b5ccbf9", HashClave.Calcular("chicho"));
        Assert.Equal("ce545786ea39ba4527f8fd50b7957ead139dc125", HashClave.Calcular("monster9"));
    }

    [Fact]
    public void LaClaveDistingueMayusculas()
    {
        Assert.NotEqual(HashClave.Calcular("chicho"), HashClave.Calcular("Chicho"));
    }
}
