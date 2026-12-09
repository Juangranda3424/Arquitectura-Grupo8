using ec.edu.monster.dto;
using ec.edu.monster.excepciones;
using ec.edu.monster.servicios;
using ec.edu.monster.vista;

namespace ec.edu.monster.controlador;

/// <summary>Consulta de movimientos de una cuenta; el servidor ya los entrega del más reciente al más antiguo.</summary>
public class MovimientoControlador : ControladorBase
{
    private readonly MovimientoVista _vista;
    private readonly MovimientoServicio _servicio;

    public MovimientoControlador(MovimientoVista vista, MovimientoServicio servicio) : base(vista)
    {
        _vista = vista;
        _servicio = servicio;
    }

    public async Task<Resultado> ConsultarAsync()
    {
        _vista.MostrarTitulo(Textos.TituloMovimientos);
        string cuenta = _vista.PedirCodigoCuenta();
        if (Vacio(cuenta))
        {
            return CampoObligatorio(Textos.CodigoCuenta);
        }

        _vista.Mostrar(Textos.Consultando);
        try
        {
            RespuestaMovimientosDto r = await _servicio.ConsultarAsync(cuenta);
            List<MovimientoDetalleDto> movimientos = r.Movimientos;
            if (movimientos.Count == 0)
            {
                _vista.Mostrar(Textos.SinMovimientos);
            }
            else
            {
                Mostrar(cuenta, movimientos);
            }
            _vista.Pausar();
            return Resultado.OperacionTerminada;
        }
        catch (ExcepcionServicio e)
        {
            return Manejar(e);
        }
        catch (Exception e) when (EsInesperado(e))
        {
            return Inesperado();
        }
    }

    private void Mostrar(string cuenta, List<MovimientoDetalleDto> movimientos)
    {
        bool hayReferencia = movimientos.Any(m => !Vacio(m.CuentaReferencia));
        var titulos = new List<string>
        {
            Textos.Numero, Textos.Fecha, Textos.Tipo, Textos.Accion, Textos.Importe, Textos.EmpleadoColumna
        };
        if (hayReferencia)
        {
            titulos.Add(Textos.CuentaReferencia);
        }

        var filas = new List<string[]>();
        foreach (MovimientoDetalleDto m in movimientos)
        {
            var fila = new string[titulos.Count];
            fila[0] = m.NumeroMovimiento ?? "";
            fila[1] = Fecha(m.Fecha) ?? "";
            fila[2] = m.TipoMovimiento ?? "";
            fila[3] = Accion(m.Accion) ?? "";
            fila[4] = Textos.Moneda(m.Importe) ?? "";
            fila[5] = m.EmpleadoNombre ?? "";
            if (hayReferencia)
            {
                fila[6] = Vacio(m.CuentaReferencia) ? "" : m.CuentaReferencia!;
            }
            filas.Add(fila);
        }

        _vista.MostrarMovimientos(Textos.MovimientosDe(cuenta), Textos.CantidadMovimientos(movimientos.Count),
            titulos.ToArray(), filas, 4);
    }

    /// <summary><c>yyyy-MM-dd</c> (con o sin hora) a <c>dd/MM/yyyy</c>; si no tiene ese formato se deja tal cual.</summary>
    internal static string? Fecha(string? valor)
    {
        if (valor is not null && valor.Length >= 10 && valor[4] == '-' && valor[7] == '-')
        {
            return valor.Substring(8, 2) + "/" + valor.Substring(5, 2) + "/" + valor.Substring(0, 4);
        }
        return valor;
    }

    /// <summary>El servidor entrega la acción como texto de dominio; se muestra Ingreso/Salida.</summary>
    internal static string? Accion(string? valor)
    {
        if (string.Equals(valor, "I", StringComparison.OrdinalIgnoreCase)
            || string.Equals(valor, "INGRESO", StringComparison.OrdinalIgnoreCase))
        {
            return Textos.AccionIngreso;
        }
        if (string.Equals(valor, "S", StringComparison.OrdinalIgnoreCase)
            || string.Equals(valor, "SALIDA", StringComparison.OrdinalIgnoreCase))
        {
            return Textos.AccionSalida;
        }
        return valor;
    }
}
