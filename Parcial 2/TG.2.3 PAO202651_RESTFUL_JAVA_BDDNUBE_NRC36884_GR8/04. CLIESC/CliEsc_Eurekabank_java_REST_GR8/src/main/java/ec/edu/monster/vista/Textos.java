package ec.edu.monster.vista;

/**
 * Textos de pantalla: los mismos valores en todos los clientes de EurekaBank (los define
 * {@code context/dominio/ESPECIFICACION_CLIENTES.md}, §8). El usuario ve siempre mensajes, nunca códigos.
 * Copia de los compartidos de la consola, sin lo propio de ella (OPCION, PULSE_ENTER, PORTADA), más los botones de los
 * clientes gráficos y la identidad del Grupo 8 (marca, integrantes, tema y navegación).
 * Los mensajes del servidor no están aquí: se muestran tal cual llegan.
 */
public final class Textos {

    // ---------------------------------------------------------------- identidad del grupo
    public static final String GRUPO = "Grupo 8";
    public static final String NRC = "NRC 36884";
    public static final String SUBTITULO_GRUPO = "Grupo 8 · Arquitectura de Software";
    public static final String INTEGRANTES = "Kevin Asmal · Josué Guallichico · Juan Granda";
    public static final String PIE_CLIENTE = "Cliente de escritorio REST · Java Swing";

    // ---------------------------------------------------------------- generales
    public static final String NOMBRE_APLICACION = "EurekaBank";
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

    // ---------------------------------------------------------------- tema y navegación
    public static final String MODO_OSCURO = "Modo oscuro";
    public static final String MODO_CLARO = "Modo claro";
    public static final String CAMBIAR_TEMA = "Cambiar entre modo claro y oscuro";
    public static final String NAVEGACION = "Navegación";
    public static final String AYUDA_ACCESO = "Acceso de empleados";
    public static final String SESION_ACTIVA = "Sesión activa";
    public static final String EMPLEADO_ETIQUETA = "Empleado";

    // ---------------------------------------------------------------- login y menú
    public static final String TITULO_LOGIN = "EurekaBank";
    public static final String USUARIO = "Usuario";
    public static final String CLAVE = "Clave";
    public static final String INICIAR_SESION = "Iniciar sesión";
    public static final String CERRAR_SESION = "Cerrar sesión";
    public static final String SESION_CERRADA = "Sesión cerrada";
    private static final String SALUDO = "¡Hola de nuevo %s %s!";
    private static final String PIE_MOVIMIENTO = "Cuenta %s · Mov. #%s";
    private static final String EMPLEADO = "Empleado: %s %s (%s)";

    public static final String LOGIN_TITULAR = "Banca en línea para empleados";
    public static final String LOGIN_DESCRIPCION =
            "Depósitos, retiros, transferencias y consulta de movimientos contra el servicio REST de EurekaBank.";
    public static final String LOGIN_PUNTO_1 = "Operaciones en segundos, con confirmación inmediata";
    public static final String LOGIN_PUNTO_2 = "Saldos y comprobantes de cada movimiento";
    public static final String LOGIN_PUNTO_3 = "Modo claro y oscuro, con tu preferencia guardada";

    public static final String TITULO_MENU = "Panel principal";
    public static final String DESCRIPCION_MENU = "Elige una operación para comenzar";
    public static final String TITULO_OPERACIONES = "Operaciones disponibles";
    public static final String OPCION_DEPOSITO = "Depósito";
    public static final String OPCION_RETIRO = "Retiro";
    public static final String OPCION_TRANSFERENCIA = "Transferencia";
    public static final String OPCION_MOVIMIENTOS = "Consultar movimientos";
    public static final String DESCRIPCION_DEPOSITO = "Registra un ingreso en una cuenta";
    public static final String DESCRIPCION_RETIRO = "Registra un retiro de una cuenta";
    public static final String DESCRIPCION_TRANSFERENCIA = "Mueve un importe entre dos cuentas";
    public static final String DESCRIPCION_MOVIMIENTOS = "Consulta los movimientos de una cuenta";

    public static final String KPI_SESION = "Sesión";
    public static final String KPI_SESION_VALOR = "Activa";
    public static final String KPI_SESION_DETALLE = "Empleado autenticado";
    public static final String KPI_OPERACIONES = "Operaciones";
    public static final String KPI_OPERACIONES_VALOR = "4";
    public static final String KPI_OPERACIONES_DETALLE = "Depósito · Retiro · Transferencia · Movimientos";
    public static final String KPI_GRUPO = "Grupo";
    public static final String KPI_GRUPO_VALOR = "GR8";
    public static final String KPI_GRUPO_DETALLE = "NRC 36884 · Arquitectura de Software";

    // ---------------------------------------------------------------- operaciones
    public static final String TITULO_DEPOSITO = "Depósito";
    public static final String TITULO_RETIRO = "Retiro";
    public static final String TITULO_TRANSFERENCIA = "Transferencia";
    public static final String TITULO_MOVIMIENTOS = "Consultar movimientos";

    public static final String AYUDA_DEPOSITO = "Ingresa un importe en la cuenta indicada";
    public static final String AYUDA_RETIRO = "Retira un importe de la cuenta indicada";
    public static final String AYUDA_TRANSFERENCIA = "Indica la cuenta de origen, la de destino y el importe";
    public static final String AYUDA_MOVIMIENTOS = "Escribe el código de cuenta para ver sus movimientos";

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
        return String.format(CAMPO_OBLIGATORIO, etiqueta.toLowerCase());
    }

    public static String saludo(String nombre, String paterno) {
        return String.format(SALUDO, nombre, paterno);
    }

    /** Pie de la tarjeta de resultado: {@code Cuenta {cuenta} · Mov. #{número}}. */
    public static String pieMovimiento(String cuenta, String numeroMovimiento) {
        return String.format(PIE_MOVIMIENTO, cuenta, numeroMovimiento);
    }

    public static String empleado(String nombre, String paterno, String codigoEmpleado) {
        return String.format(EMPLEADO, nombre, paterno, codigoEmpleado);
    }

    public static String movimientosDe(String cuenta) {
        return String.format(MOVIMIENTOS_DE, cuenta);
    }

    public static String cantidadMovimientos(int cantidad) {
        return String.format(CANTIDAD_MOVIMIENTOS, cantidad);
    }
}
