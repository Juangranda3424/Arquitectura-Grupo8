using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>
/// Textos de pantalla: los mismos valores en todos los clientes de EurekaBank.
/// Copia de los compartidos de la consola, sin lo propio de ella (Opcion, OpcionInvalida, PulseEnter, Portada), más los
/// botones y el pie de la tarjeta de los clientes gráficos. El usuario ve siempre mensajes, nunca códigos.
/// Los mensajes del servidor no están aquí: se muestran tal cual llegan.
/// </summary>
public static class Textos
{
    // ---------------------------------------------------------------- identidad del grupo (§S8)
    public const string NombreAplicacion = "EurekaBank";
    public const string SubtituloGrupo = "Grupo 8 · Arquitectura de Software";
    public const string Integrantes = "Kevin Asmal · Josué Guallichico · Juan Granda";
    public const string AyudaTema = "Cambiar entre modo claro y oscuro";
    public const string ModoClaro = "Modo claro";
    public const string ModoOscuro = "Modo oscuro";
    public const string SesionActiva = "Sesión activa";

    // ---------------------------------------------------------------- generales
    public const string Cancelar = "Cancelar";
    public const string Salir = "Salir";
    public const string Depositar = "Depositar";
    public const string Retirar = "Retirar";
    public const string Transferir = "Transferir";
    public const string Consultar = "Consultar";
    public const string Procesando = "Procesando…";
    public const string Consultando = "Consultando…";
    public const string IniciandoSesion = "Iniciando sesión…";
    public const string ErrorInesperado = "Ocurrió un error inesperado, intente nuevamente";
    public const string SesionNoValida = "Su sesión ya no es válida, inicie sesión nuevamente";

    // ---------------------------------------------------------------- login y menú
    public const string TituloLogin = "Inicio de sesión";
    public const string SubtituloLogin = "Ingresa con tu usuario de EurekaBank";
    public const string Usuario = "Usuario";
    public const string Clave = "Clave";
    public const string IniciarSesion = "Iniciar sesión";
    public const string CerrarSesion = "Cerrar sesión";
    public const string SesionCerrada = "Sesión cerrada";
    public const string TituloMenu = "Menú principal";
    public const string OpcionDeposito = "Depósito";
    public const string OpcionRetiro = "Retiro";
    public const string OpcionTransferencia = "Transferencia";
    public const string OpcionMovimientos = "Consultar movimientos";
    public const string NavMenu = "Menú";
    public const string NavMovimientos = "Movimientos";
    public const string SubtituloMenu = "¿Qué operación desea realizar?";
    public const string SubtituloOperacion = "Ingresa los datos de la operación";
    public const string SubtituloConsulta = "Consulta el historial de movimientos de una cuenta";
    public const string DescripcionDeposito = "Registra un ingreso en una cuenta";
    public const string DescripcionRetiro = "Registra un egreso en una cuenta";
    public const string DescripcionTransferencia = "Mueve saldo entre dos cuentas";
    public const string DescripcionMovimientos = "Historial de movimientos por cuenta";

    // ---------------------------------------------------------------- operaciones
    public const string TituloDeposito = "Depósito";
    public const string TituloRetiro = "Retiro";
    public const string TituloTransferencia = "Transferencia";
    public const string TituloMovimientos = "Consultar movimientos";
    public const string ExitoDeposito = "Depósito realizado correctamente";
    public const string ExitoRetiro = "Retiro realizado correctamente";
    public const string ExitoTransferencia = "Transferencia realizada correctamente";
    public const string CodigoCuenta = "Código de cuenta";
    public const string CuentaOrigen = "Cuenta de origen";
    public const string CuentaDestino = "Cuenta de destino";
    public const string Importe = "Importe";
    public const string Cuenta = "Cuenta";
    public const string SaldoAnterior = "Saldo anterior";
    public const string SaldoNuevo = "Saldo nuevo";
    public const string NumeroMovimiento = "N.º de movimiento";

    // ---------------------------------------------------------------- movimientos
    public const string SinMovimientos = "La cuenta no tiene movimientos.";
    public const string Numero = "N.º";
    public const string Fecha = "Fecha";
    public const string Tipo = "Tipo";
    public const string Accion = "Acción";
    public const string EmpleadoColumna = "Empleado";
    public const string CuentaReferencia = "Cuenta de referencia";
    public const string AccionIngreso = "Ingreso";
    public const string AccionSalida = "Salida";

    /// <summary><c>El campo {campo} es obligatorio</c>, con la etiqueta de pantalla en minúscula.</summary>
    public static string CampoObligatorio(string etiqueta) =>
        $"El campo {etiqueta.ToLowerInvariant()} es obligatorio";

    /// <summary>Saludo que encabeza el menú principal.</summary>
    public static string Saludo(string? nombre, string? paterno) => $"¡Hola de nuevo {nombre} {paterno}!";

    /// <summary>
    /// Presentación de un importe o saldo: símbolo <c>$</c>, separador de miles y dos decimales (<c>7000.00</c> →
    /// <c>$7,000.00</c>). Es solo visual: lo que se envía al servidor no lleva símbolo ni separador. Un texto que no
    /// es un decimal válido (o nulo) se devuelve tal cual. Siempre con cultura invariante: no depende del equipo.
    /// </summary>
    public static string? Moneda(string? valor)
    {
        if (valor is not null
            && decimal.TryParse(valor.Trim(),
                NumberStyles.AllowLeadingSign | NumberStyles.AllowDecimalPoint | NumberStyles.AllowExponent,
                CultureInfo.InvariantCulture, out decimal numero))
        {
            // Mitad hacia el par, como el DecimalFormat de la referencia Java.
            decimal redondeado = Math.Round(numero, 2, MidpointRounding.ToEven);
            return "$" + redondeado.ToString("#,##0.00", CultureInfo.InvariantCulture);
        }
        return valor;
    }

    /// <summary>Pie de la tarjeta de resultado: <c>Cuenta {cuenta} · Mov. #{número}</c>.</summary>
    public static string PieMovimiento(string? cuenta, string? numeroMovimiento) =>
        $"Cuenta {cuenta} · Mov. #{numeroMovimiento}";

    public static string MovimientosDe(string cuenta) => $"Movimientos de la cuenta {cuenta}";

    public static string CantidadMovimientos(int cantidad) =>
        $"{cantidad.ToString(CultureInfo.InvariantCulture)} movimiento(s)";
}
