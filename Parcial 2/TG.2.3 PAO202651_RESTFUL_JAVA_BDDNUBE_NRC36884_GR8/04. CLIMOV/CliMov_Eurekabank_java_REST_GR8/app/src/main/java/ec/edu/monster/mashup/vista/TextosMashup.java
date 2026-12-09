package ec.edu.monster.mashup.vista;

import java.util.Locale;

/**
 * Textos de pantalla del Mashup: los mismos del Mashup web. Aparte de {@code vista.Textos}, que comparten todos los
 * clientes del SOA y no debe mezclarse con lo del Mashup. Los mensajes del servidor no están aquí: se muestran tal
 * cual llegan.
 */
public final class TextosMashup {

    public static final String NOMBRE_APLICACION = "EurekaBank Mashup";

    // ---------------------------------------------------------------- generales
    public static final String VOLVER = "Volver";
    public static final String CONSULTANDO = "Consultando…";
    public static final String PROCESANDO = "Procesando…";
    public static final String CUENTA_NO_EXISTE = "La cuenta no existe";

    // ---------------------------------------------------------------- acceso
    public static final String TITULO_LOGIN = "EurekaBank Mashup";
    public static final String USUARIO = "Usuario";
    public static final String CLAVE = "Contraseña";
    public static final String INICIAR_SESION = "Iniciar sesión";
    public static final String INICIANDO_SESION = "Iniciando sesión…";
    public static final String CAMPOS_VACIOS = "Ingrese el usuario y la contraseña";
    public static final String BOTON_SOA = "SOA";
    public static final String BOTON_MASHUP = "Mashup";
    public static final String SESION_CERRADA = "Sesión cerrada correctamente";
    public static final String CERRAR_SESION = "Cerrar sesión";

    // ---------------------------------------------------------------- panel
    public static final String TITULO_PANEL = "Panel principal";
    public static final String ADMINISTRADOR = "(administrador)";
    private static final String BIENVENIDA = "Bienvenido, %s";

    public static final String OPCION_CUENTAS = "Mis cuentas";
    public static final String DESCRIPCION_CUENTAS = "Consultar cuentas y saldos";
    public static final String OPCION_MOVIMIENTOS = "Movimientos";
    public static final String DESCRIPCION_MOVIMIENTOS = "Historial, depósitos y retiros";
    public static final String OPCION_CONVERSION = "Conversión monetaria";
    public static final String DESCRIPCION_CONVERSION = "Consultar tasas externas";
    public static final String OPCION_PAGO_QR = "Pagar con QR";
    public static final String DESCRIPCION_PAGO_QR = "Pagar a establecimientos";
    public static final String OPCION_HISTORIAL_PAGOS = "Historial de pagos";
    public static final String DESCRIPCION_HISTORIAL_PAGOS = "Consultar comprobantes";
    public static final String OPCION_COMERCIOS = "Comercios";
    public static final String DESCRIPCION_COMERCIOS = "Registrar comercios y generar QR";
    public static final String OPCION_AGENCIAS = "Agencias y rutas";
    public static final String DESCRIPCION_AGENCIAS = "Ubicar agencias en el mapa";
    public static final String OPCION_PERFIL = "Mi perfil";
    public static final String DESCRIPCION_PERFIL = "Consultar información personal";

    // ---------------------------------------------------------------- perfil
    public static final String TITULO_PERFIL = "Mi perfil";
    public static final String NOMBRE = "Nombre";
    public static final String IDENTIFICACION = "Identificación";
    public static final String CORREO = "Correo";
    public static final String TELEFONO = "Teléfono";
    public static final String NO_REGISTRADO = "No registrado";

    // ---------------------------------------------------------------- cuentas
    public static final String TITULO_CUENTAS = "Mis cuentas";
    public static final String SIN_CUENTAS = "No tiene cuentas registradas.";
    public static final String VER_MOVIMIENTOS = "Movimientos";
    public static final String SALDO_DISPONIBLE = "Saldo disponible";
    public static final String SALDO = "Saldo";

    // ---------------------------------------------------------------- movimientos
    public static final String TITULO_MOVIMIENTOS = "Movimientos";
    public static final String CUENTA = "Cuenta";
    public static final String CONSULTAR = "Consultar";
    public static final String REGISTRAR_OPERACION = "Registrar operación";
    public static final String OPERACION = "Operación";
    public static final String DEPOSITO = "Depósito";
    public static final String RETIRO = "Retiro";
    public static final String VALOR = "Valor";
    public static final String REGISTRAR = "Registrar";
    public static final String HISTORIAL = "Historial";
    public static final String SIN_MOVIMIENTOS = "La cuenta no tiene movimientos.";
    public static final String CUENTA_INACTIVA = "Esta cuenta está inactiva y no admite operaciones";

    // ---------------------------------------------------------------- conversión
    public static final String TITULO_CONVERSION = "Conversión monetaria";
    public static final String CONVERTIR_SALDO_TITULO = "Convertir el saldo de una cuenta";
    public static final String MONEDA_DESTINO = "Moneda de destino";
    public static final String CONVERTIR_SALDO = "Convertir saldo";
    public static final String CONVERTIR_IMPORTE_TITULO = "Convertir un importe";
    public static final String IMPORTE = "Importe";
    public static final String MONEDA_ORIGEN = "Moneda de origen";
    public static final String CONVERTIR_IMPORTE = "Convertir importe";
    public static final String MISMA_MONEDA = "Misma moneda: no se consultó la tasa";
    private static final String SALDO_DE_CUENTA = "Saldo de la cuenta %s";
    private static final String EQUIVALE = "%s equivale a";
    private static final String TASA_DEL = "Tasa de referencia del %s";
    private static final String CUENTA_ITEM = "%s - %s (%s)";
    private static final String CUENTA_CON_SALDO = "%s - %s %s";
    private static final String MONEDA_Y_MONTO = "%s %s";
    private static final String DETALLE_CUENTA = "%s · %s";
    private static final String ETIQUETA_VALOR = "%s: %s";

    // ---------------------------------------------------------------- pago con QR
    public static final String TITULO_PAGO_QR = "Pagar con QR";
    public static final String INSTRUCCION_QR =
            "Enfoque el código QR del establecimiento con la cámara o cargue una imagen del código.";
    public static final String ESCANEAR = "Escanear con la cámara";
    public static final String CARGAR_IMAGEN = "Cargar imagen";
    public static final String MANUAL_TITULO = "O introduzca el código manualmente";
    public static final String CODIGO_ESTABLECIMIENTO = "Código del establecimiento";
    public static final String BUSCAR_ESTABLECIMIENTO = "Buscar establecimiento";
    public static final String PROMPT_ESCANER = "Enfoque el código QR del establecimiento";
    public static final String IMAGEN_SIN_QR = "No se encontró un código QR en la imagen";
    public static final String IMAGEN_ILEGIBLE = "No se pudo leer la imagen";

    // ---------------------------------------------------------------- confirmación del pago
    public static final String TITULO_CONFIRMAR = "Confirmar pago";
    public static final String ESTABLECIMIENTO = "Establecimiento";
    public static final String RUC = "RUC";
    public static final String DIRECCION = "Dirección";
    public static final String DATOS_PAGO = "Datos del pago";
    public static final String CUENTA_ORIGEN = "Cuenta de origen";
    public static final String IMPORTE_PAGAR = "Importe a pagar (USD)";
    public static final String REVISE = "Revise el establecimiento y el importe antes de confirmar.";
    public static final String CONFIRMAR_PAGO = "Confirmar pago";
    public static final String CANCELAR = "Cancelar";
    public static final String SIN_CUENTAS_ACTIVAS = "No tiene cuentas activas para pagar";

    // ---------------------------------------------------------------- comprobante e historial de pagos
    public static final String TITULO_COMPROBANTE = "Comprobante de pago";
    public static final String INSTITUCION = "Institución";
    public static final String NOMBRE_BANCO = "EurekaBank";
    public static final String REFERENCIA = "Referencia";
    public static final String CLIENTE = "Cliente";
    public static final String TIPO_OPERACION = "Tipo de operación";
    public static final String PAGO_QR = "Pago QR";
    public static final String ESTADO = "Estado";
    public static final String FECHA = "Fecha";
    public static final String NOTA_COMPROBANTE = "Comprobante de un pago simulado, sin valor financiero.";
    public static final String BOTON_HISTORIAL = "Historial de pagos";
    public static final String TITULO_HISTORIAL_PAGOS = "Historial de pagos";
    public static final String SIN_PAGOS = "Todavía no ha realizado pagos con QR.";
    public static final String VER_COMPROBANTE = "Ver";

    // ---------------------------------------------------------------- comercios y QR (administrador)
    public static final String TITULO_COMERCIOS = "Comercios";
    public static final String SIN_COMERCIOS = "No hay comercios registrados.";
    public static final String CUENTA_RECEPTORA = "Cuenta receptora";
    public static final String VER_QR = "Ver QR";
    public static final String GENERAR_QR = "Generar QR";
    public static final String QR_NO_DISPONIBLE = "No disponible";
    public static final String REGISTRAR_COMERCIO = "Registrar comercio";
    public static final String NOMBRE_COMERCIO = "Nombre del comercio";
    public static final String RUC_13 = "RUC (13 dígitos)";
    public static final String TELEFONO_OPCIONAL = "Teléfono (opcional)";
    public static final String COMERCIO_REGISTRADO = "Comercio registrado correctamente";
    public static final String TITULO_QR = "Código QR";
    public static final String QR_ALT = "Código QR de pago del comercio";
    public static final String DESCARGAR_IMAGEN = "Descargar imagen";
    public static final String COMPARTIR = "Compartir";
    public static final String IMAGEN_GUARDADA = "Imagen guardada";
    public static final String IMAGEN_NO_GUARDADA = "No se pudo guardar la imagen";
    public static final String IMAGEN_NO_COMPARTIDA = "No se pudo compartir la imagen";
    public static final String COMPARTIR_QR = "Compartir código QR";

    // ---------------------------------------------------------------- agencias y rutas
    public static final String TITULO_AGENCIAS = "Agencias y rutas";

    private TextosMashup() {
    }

    /** {@code Bienvenido, Juan Pérez.} o {@code Bienvenido, Admin (administrador).}. */
    public static String bienvenida(String nombre, boolean admin) {
        String texto = String.format(Locale.ROOT, BIENVENIDA, nombre);
        return admin ? texto + " " + ADMINISTRADOR + "." : texto + ".";
    }

    /** Opción de un selector de cuentas: {@code 22000011111 - AHORROS (USD)}. */
    public static String cuentaItem(String numero, String tipo, String moneda) {
        return String.format(Locale.ROOT, CUENTA_ITEM, numero, tipo, moneda);
    }

    /** Opción del selector de la conversión: {@code 22000011111 - USD 1,000.00}. */
    public static String cuentaConSaldo(String numero, String moneda, String saldo) {
        return String.format(Locale.ROOT, CUENTA_CON_SALDO, numero, moneda, saldo);
    }

    /** {@code USD 2,500.00}. */
    public static String monedaYMonto(String moneda, String monto) {
        return String.format(Locale.ROOT, MONEDA_Y_MONTO, moneda, monto);
    }

    /** {@code RUC: 1799999999001}. */
    public static String etiquetaValor(String etiqueta, String valor) {
        return String.format(Locale.ROOT, ETIQUETA_VALOR, etiqueta, valor);
    }

    /** {@code AHORROS · ACTIVA}. */
    public static String detalleCuenta(String tipo, String estado) {
        return String.format(Locale.ROOT, DETALLE_CUENTA, tipo, estado);
    }

    /** {@code Saldo 1,050.25}, el saldo tras un movimiento. */
    public static String saldoTras(String saldo) {
        return String.format(Locale.ROOT, MONEDA_Y_MONTO, SALDO, saldo);
    }

    /** {@code Saldo de la cuenta 22000011111}. */
    public static String saldoDeCuenta(String numero) {
        return String.format(Locale.ROOT, SALDO_DE_CUENTA, numero);
    }

    /** {@code USD 100.00 equivale a}. */
    public static String equivale(String importe) {
        return String.format(Locale.ROOT, EQUIVALE, importe);
    }

    /** {@code Tasa de referencia del 01/12/2026}. */
    public static String tasaDel(String fecha) {
        return String.format(Locale.ROOT, TASA_DEL, fecha);
    }
}
