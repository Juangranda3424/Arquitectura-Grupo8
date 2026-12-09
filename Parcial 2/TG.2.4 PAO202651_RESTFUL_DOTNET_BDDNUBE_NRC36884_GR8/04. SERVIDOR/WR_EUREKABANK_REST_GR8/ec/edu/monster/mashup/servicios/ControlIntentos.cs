using System.Collections.Concurrent;

namespace ec.edu.monster.mashup.servicios;

/// <summary>
/// Frena la fuerza bruta: tras cinco fallos seguidos bloquea la clave (usuario y origen) cinco minutos.
/// Se guarda en memoria.
/// </summary>
public class ControlIntentos(TimeProvider reloj)
{
    public const int MaximoFallos = 5;
    public static readonly TimeSpan Bloqueo = TimeSpan.FromMinutes(5);

    private record Registro(int Fallos, DateTimeOffset Ultimo);

    private readonly ConcurrentDictionary<string, Registro> _registros = new();

    public bool EstaBloqueado(string clave) =>
        _registros.TryGetValue(clave, out var registro) && !Vencido(registro) && registro.Fallos >= MaximoFallos;

    public void RegistrarFallo(string clave)
    {
        foreach (var par in _registros.Where(p => Vencido(p.Value)))
        {
            _registros.TryRemove(par);
        }
        var ahora = reloj.GetUtcNow();
        _registros.AddOrUpdate(clave, _ => new Registro(1, ahora),
            (_, anterior) => new Registro(anterior.Fallos + 1, ahora));
    }

    public void Limpiar(string clave) => _registros.TryRemove(clave, out _);

    private bool Vencido(Registro registro) => reloj.GetUtcNow() >= registro.Ultimo + Bloqueo;
}
