package ec.edu.monster.vista;

import java.util.Locale;

/**
 * Textos de pantalla: los mismos valores en todos los clientes de EurekaBank (los define
 * {@code context/dominio/ESPECIFICACION_CLIENTES.md}, §8). El usuario ve siempre mensajes, nunca códigos.
 * Copia de los compartidos de los demás clientes, sin lo propio de la consola (OPCION, PULSE_ENTER, PORTADA).
 * Viven aquí y no en {@code strings.xml} (salvo {@code app_name}, que Android exige para el manifiesto).
 * Los mensajes del servidor no están aquí: se muestran tal cual llegan.
 */
public final class Textos {

    // ---------------------------------------------------------------- generales
    public static final String NOMBRE_APLICACION = "EurekaBank";
    /** Identidad compartida del Grupo 8 (S8): subtítulo de la marca. */
    public static final String SUBTITULO_GRUPO = "Grupo 8 · Arquitectura de Software";
    /** Identidad compartida del Grupo 8 (S8): integrantes, en el acceso, el panel lateral y el pie. */
    public static final String INTEGRANTES = "Kevin Asmal · Josué Guallichico · Juan Granda";
    /** Encabezado de la sección de operaciones del menú. */
    public static final String OPERACIONES = "Operaciones";
    /** Texto de la tarjeta KPI del menú. */
    public static final String SESION_ACTIVA = "Sesión activa · EurekaBank";
    public static final String CANCELAR = "Cancelar";
    public static final String SALIR = "Salir";
    public static final String PROCESANDO = "Procesando…";
    public static final String DEPOSITAR = "Depositar";
    public static final String RETIRAR = "Retirar";
    public static final String TRANSFERIR = "Transferir";
    public static final String CONSULTAR = "Consultar";
    public static final String CONSULTANDO = "Consultando…";
    public static final String INICIANDO_SESION = "Iniciando sesión…";
    public static final String ERROR_INESPERADO = "Ocurrió un error inesperado, intente nuevamente";
    public static final String SESION_NO_VALIDA = "Su sesión ya no es válida, inicie sesión nuevamente";
    private static final String CAMPO_OBLIGATORIO = "El campo %s es obligatorio";

    // ---------------------------------------------------------------- login y menú
    public static final String TITULO_LOGIN = "EUREKABANK";
    public static final String USUARIO = "Usuario";
    public static final String CLAVE = "Clave";
    public static final String INICIAR_SESION = "Iniciar sesión";
    public static final String CERRAR_SESION = "Cerrar sesión";
    public static final String SESION_CERRADA = "Sesión cerrada";
    private static final String SALUDO = "¡Hola de nuevo %s %s!";
    private static final String PIE_MOVIMIENTO = "Cuenta %s · Mov. #%s";
    private static final String NUMERO_ITEM = "%s %s";
    private static final String FECHA_EMPLEADO = "%s · %s";
    private static final String REFERENCIA_ITEM = "%s: %s";
    private static final String VARIACION = "%s → %s";
    private static final String EMPLEADO = "Empleado: %s %s (%s)";

    public static final String TITULO_MENU = "Menú principal";
    public static final String OPCION_DEPOSITO = "Depósito";
    public static final String OPCION_RETIRO = "Retiro";
    public static final String OPCION_TRANSFERENCIA = "Transferencia";
    public static final String OPCION_MOVIMIENTOS = "Consultar movimientos";

    // ---------------------------------------------------------------- operaciones
    public static final String TITULO_DEPOSITO = "Depósito";
    public static final String TITULO_RETIRO = "Retiro";
    public static final String TITULO_TRANSFERENCIA = "Transferencia";
    public static final String TITULO_MOVIMIENTOS = "Consultar movimientos";

    public static final String EXITO_DEPOSITO = "Depósito realizado correctamente";
    public static final String EXITO_RETIRO = "Retiro realizado correctamente";
    public static final String EXITO_TRANSFERENCIA = "Transferencia realizada correctamente";

    public static final String CODIGO_CUENTA = "Código de cuenta";
    public static final String CUENTA_ORIGEN = "Cuenta de origen";
    public static final String CUENTA_DESTINO = "Cuenta de destino";
    public static final String IMPORTE = "Importe";

    public static final String CUENTA = "Cuenta";
    public static final String SALDO_ANTERIOR = "Saldo anterior";
    public static final String SALDO_NUEVO = "Saldo nuevo";
    public static final String NUMERO_MOVIMIENTO = "N.º de movimiento";

    // ---------------------------------------------------------------- movimientos
    public static final String SIN_MOVIMIENTOS = "La cuenta no tiene movimientos.";
    public static final String NUMERO = "N.º";
    public static final String FECHA = "Fecha";
    public static final String TIPO = "Tipo";
    public static final String ACCION = "Acción";
    public static final String EMPLEADO_COLUMNA = "Empleado";
    public static final String CUENTA_REFERENCIA = "Cuenta de referencia";
    public static final String ACCION_INGRESO = "Ingreso";
    public static final String ACCION_SALIDA = "Salida";
    private static final String MOVIMIENTOS_DE = "Movimientos de la cuenta %s";
    private static final String CANTIDAD_MOVIMIENTOS = "%d movimiento(s)";

    private Textos() {
    }

    /** {@code El campo {campo} es obligatorio}, con la etiqueta de pantalla en minúscula. */
    public static String campoObligatorio(String etiqueta) {
        return String.format(CAMPO_OBLIGATORIO, etiqueta.toLowerCase(Locale.ROOT));
    }

    public static String saludo(String nombre, String paterno) {
        return String.format(SALUDO, nombre, paterno);
    }

    /** Pie de la tarjeta de resultado: {@code Cuenta {cuenta} · Mov. #{número}}. */
    public static String pieMovimiento(String cuenta, String numeroMovimiento) {
        return String.format(PIE_MOVIMIENTO, cuenta, numeroMovimiento);
    }

    /** Variación de saldo de la tarjeta de resultado: {@code {antes} → {después}}, ya formateados. */
    public static String variacion(String antes, String despues) {
        return String.format(VARIACION, antes, despues);
    }

    /** Primera línea de un movimiento: {@code N.º {número}}. */
    public static String numeroMovimientoItem(String numero) {
        return String.format(NUMERO_ITEM, NUMERO, numero);
    }

    /** Tercera línea de un movimiento: {@code {fecha} · {empleado}}, con la fecha ya formateada. */
    public static String fechaEmpleado(String fecha, String empleado) {
        return String.format(FECHA_EMPLEADO, fecha, empleado);
    }

    /** Cuarta línea de un movimiento, solo si existe: {@code Cuenta de referencia: {cuenta}}. */
    public static String cuentaReferenciaItem(String cuenta) {
        return String.format(REFERENCIA_ITEM, CUENTA_REFERENCIA, cuenta);
    }

    public static String empleado(String nombre, String paterno, String codigoEmpleado) {
        return String.format(EMPLEADO, nombre, paterno, codigoEmpleado);
    }

    public static String movimientosDe(String cuenta) {
        return String.format(MOVIMIENTOS_DE, cuenta);
    }

    public static String cantidadMovimientos(int cantidad) {
        return String.format(Locale.ROOT, CANTIDAD_MOVIMIENTOS, cantidad);
    }
}
