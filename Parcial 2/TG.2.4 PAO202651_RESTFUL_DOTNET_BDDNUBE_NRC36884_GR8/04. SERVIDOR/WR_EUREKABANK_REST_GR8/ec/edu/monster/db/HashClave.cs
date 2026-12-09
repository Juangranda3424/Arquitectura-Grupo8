using System.Security.Cryptography;
using System.Text;

namespace ec.edu.monster.db;

/// <summary>
/// Hash con el que se guarda la clave del usuario en la base de datos: SHA-1 en 40 caracteres
/// hexadecimales, el mismo valor que produce <c>HASHBYTES('SHA1', ...)</c> de SQL Server (que lo
/// devuelve en mayúscula; aquí sale en minúscula y la comparación no distingue el hexadecimal).
/// </summary>
public static class HashClave
{
    public static string Calcular(string clave) =>
        Convert.ToHexStringLower(SHA1.HashData(Encoding.UTF8.GetBytes(clave)));
}
