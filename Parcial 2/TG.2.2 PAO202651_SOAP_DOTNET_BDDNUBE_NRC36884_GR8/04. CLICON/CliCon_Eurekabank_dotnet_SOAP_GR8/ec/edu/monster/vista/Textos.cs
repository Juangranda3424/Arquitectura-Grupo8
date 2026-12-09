using System.Globalization;

namespace ec.edu.monster.vista;

/// <summary>
/// Textos de pantalla: los mismos valores en todos los clientes de EurekaBank, con la identidad del Grupo 8 de la
/// portada compartida S8. El usuario ve siempre mensajes, nunca códigos.
/// Los mensajes del servidor no están aquí: se muestran tal cual llegan.
/// </summary>
public static class Textos
{
    // ---------------------------------------------------------------- marca (identidad compartida S8)
    /// <summary>Cabecera de la aplicación en la consola: <c>EUREKABANK · GRUPO 8</c>.</summary>
    public const string MarcaCabecera = "EUREKABANK · GRUPO 8";
    public const string NombreAplicacion = "EurekaBank";
    public const string Subtitulo = "Grupo 8 · Arquitectura de Software";
    public const string Integrantes = "Kevin Asmal · Josué Guallichico · Juan Granda";
    public const string Cliente = "Cliente de consola · SOAP · .NET";
    public const string Tema = "Tema";
    public const string OpcionTema = "Cambiar tema (claro/oscuro)";
    public const string AyudaTema = "Escriba /tema en cualquier pregunta para cambiar entre claro y oscuro";
    public const string AyudaColor = "Colores: EUREKA_COLOR=1 los activa y NO_COLOR=1 los apaga";

    // ---------------------------------------------------------------- generales
    public const string Opcion = "Opción";
    public const string Opciones = "Opciones";
    public const string OpcionInvalida = "Opción inválida";
    public const string Cancelar = "Cancelar";
    public const string Salir = "Salir";
    public const string PulseEnter = "Presione Enter para continuar";
    public const string AyudaMenu = "Escriba el número de la opción y presione Enter";
    public const string Procesando = "Procesando…";
    public const string Consultando = "Consultando…";
    public const string IniciandoSesion = "Iniciando sesión…";
    public const string ErrorInesperado = "Ocurrió un error inesperado, intente nuevamente";
    public const string SesionNoValida = "Su sesión ya no es válida, inicie sesión nuevamente";

    /// <summary>
    /// Arte ASCII que se muestra una sola vez al iniciar la aplicación. Los saltos de línea se normalizan a LF
    /// sea cual sea el fin de línea del archivo fuente.
    /// </summary>
    public static readonly string Portada = """
 _____                                                                                                      _____
( ___ )----------------------------------------------------------------------------------------------------( ___ )
 |   |                                                                                                      |   |
 |   | $$$$$$$$\ $$\   $$\ $$$$$$$\  $$$$$$$$\ $$\   $$\  $$$$$$\  $$$$$$$\   $$$$$$\  $$\   $$\ $$\   $$\  |   |
 |   | $$  _____|$$ |  $$ |$$  __$$\ $$  _____|$$ | $$  |$$  __$$\ $$  __$$\ $$  __$$\ $$$\  $$ |$$ | $$  | |   |
 |   | $$ |      $$ |  $$ |$$ |  $$ |$$ |      $$ |$$  / $$ /  $$ |$$ |  $$ |$$ /  $$ |$$$$\ $$ |$$ |$$  /  |   |
 |   | $$$$$\    $$ |  $$ |$$$$$$$  |$$$$$\    $$$$$  /  $$$$$$$$ |$$$$$$$\ |$$$$$$$$ |$$ $$\$$ |$$$$$  /   |   |
 |   | $$  __|   $$ |  $$ |$$  __$$< $$  __|   $$  $$<   $$  __$$ |$$  __$$\ $$  __$$ |$$ \$$$$ |$$  $$<    |   |
 |   | $$ |      $$ |  $$ |$$ |  $$ |$$ |      $$ |\$$\  $$ |  $$ |$$ |  $$ |$$ |  $$ |$$ |\$$$ |$$ |\$$\   |   |
 |   | $$$$$$$$\ \$$$$$$  |$$ |  $$ |$$$$$$$$\ $$ | \$$\ $$ |  $$ |$$$$$$$  |$$ |  $$ |$$ | \$$ |$$ | \$$\  |   |
 |   | \________| \______/ \__|  \__|\________|\__|  \__|\__|  \__|\_______/ \__|  \__|\__|  \__|\__|  \__| |   |
 |___|                                                                                                      |___|
(_____)----------------------------------------------------------------------------------------------------(_____)
""".ReplaceLineEndings("\n");

    // ---------------------------------------------------------------- login y menú
    public const string TituloLogin = "Inicio de sesión";
    public const string AyudaLogin = "Ingrese su usuario y clave de empleado";
    public const string SesionActiva = "Sesión activa";
    public const string Usuario = "Usuario";
    public const string Clave = "Clave";
    public const string IniciarSesion = "Iniciar sesión";
    public const string CerrarSesion = "Cerrar sesión";
    public const string SesionCerrada = "Sesión cerrada";
    public const string TituloMenu = "Menú principal";

    /// <summary>
    /// Portada en texto plano (terminal sin color): el arte ASCII y la identidad del Grupo 8 —marca, subtítulo,
    /// integrantes y cliente—, sin espacios finales ni retornos de carro.
    /// </summary>
    public static string PortadaConIdentidad =>
        Portada.TrimEnd()
        + "\n\n  " + MarcaCabecera
        + "\n  " + Subtitulo
        + "\n  " + Integrantes
        + "\n  " + Cliente;

    public const string OpcionDeposito = "Depósito";
    public const string OpcionRetiro = "Retiro";
    public const string OpcionTransferencia = "Transferencia";
    public const string OpcionMovimientos = "Consultar movimientos";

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

    public static string MovimientosDe(string cuenta) => $"Movimientos de la cuenta {cuenta}";

    public static string CantidadMovimientos(int cantidad) =>
        $"{cantidad.ToString(CultureInfo.InvariantCulture)} movimiento(s)";
}
