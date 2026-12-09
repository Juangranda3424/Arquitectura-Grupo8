package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Textos de pantalla: los mismos valores en todos los clientes de EurekaBank (los define
 * {@code context/dominio/ESPECIFICACION_CLIENTES.md}, §8). El usuario ve siempre mensajes, nunca códigos.
 * Los mensajes del servidor no están aquí: se muestran tal cual llegan.
 */
public final class Textos {

    // ---------------------------------------------------------------- generales
    public static final String NOMBRE_APLICACION = "EurekaBank";
    public static final String OPCION = "Opción";
    public static final String OPCION_INVALIDA = "Opción inválida";
    public static final String CANCELAR = "Cancelar";
    public static final String SALIR = "Salir";
    public static final String PULSE_ENTER = "Presione Enter para continuar";
    public static final String PROCESANDO = "Procesando…";
    public static final String CONSULTANDO = "Consultando…";
    public static final String INICIANDO_SESION = "Iniciando sesión…";
    public static final String ERROR_INESPERADO = "Ocurrió un error inesperado, intente nuevamente";
    public static final String SESION_NO_VALIDA = "Su sesión ya no es válida, inicie sesión nuevamente";
    private static final String CAMPO_OBLIGATORIO = "El campo %s es obligatorio";

    /**
     * Arte ASCII que se muestra una sola vez al iniciar la aplicación
     */
    public static final String PORTADA = """
         _____                                                                                                      _____ 
        ( ___ )----------------------------------------------------------------------------------------------------( ___ )
         |   |                                                                                                      |   | 
         |   | $$$$$$$$\\ $$\\   $$\\ $$$$$$$\\  $$$$$$$$\\ $$\\   $$\\  $$$$$$\\  $$$$$$$\\   $$$$$$\\  $$\\   $$\\ $$\\   $$\\  |   | 
         |   | $$  _____|$$ |  $$ |$$  __$$\\ $$  _____|$$ | $$  |$$  __$$\\ $$  __$$\\ $$  __$$\\ $$$\\  $$ |$$ | $$  | |   | 
         |   | $$ |      $$ |  $$ |$$ |  $$ |$$ |      $$ |$$  / $$ /  $$ |$$ |  $$ |$$ /  $$ |$$$$\\ $$ |$$ |$$  /  |   | 
         |   | $$$$$\\    $$ |  $$ |$$$$$$$  |$$$$$\\    $$$$$  /  $$$$$$$$ |$$$$$$$\\ |$$$$$$$$ |$$ $$\\$$ |$$$$$  /   |   | 
         |   | $$  __|   $$ |  $$ |$$  __$$< $$  __|   $$  $$<   $$  __$$ |$$  __$$\\ $$  __$$ |$$ \\$$$$ |$$  $$<    |   | 
         |   | $$ |      $$ |  $$ |$$ |  $$ |$$ |      $$ |\\$$\\  $$ |  $$ |$$ |  $$ |$$ |  $$ |$$ |\\$$$ |$$ |\\$$\\   |   | 
         |   | $$$$$$$$\\ \\$$$$$$  |$$ |  $$ |$$$$$$$$\\ $$ | \\$$\\ $$ |  $$ |$$$$$$$  |$$ |  $$ |$$ | \\$$ |$$ | \\$$\\  |   | 
         |   | \\________| \\______/ \\__|  \\__|\\________|\\__|  \\__|\\__|  \\__|\\_______/ \\__|  \\__|\\__|  \\__|\\__|  \\__| |   | 
         |___|                                                                                                      |___| 
        (_____)----------------------------------------------------------------------------------------------------(_____)
            """;

    // ---------------------------------------------------------------- login y menú
    public static final String TITULO_LOGIN = "Inicio de sesión";
    public static final String USUARIO = "Usuario";
    public static final String CLAVE = "Clave";
    public static final String INICIAR_SESION = "Iniciar sesión";
    public static final String CERRAR_SESION = "Cerrar sesión";
    public static final String SESION_CERRADA = "Sesión cerrada";
    private static final String SALUDO = "¡Hola de nuevo %s %s!";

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
        return String.format(CAMPO_OBLIGATORIO, etiqueta.toLowerCase());
    }

    /** Saludo que encabeza el menú principal. */
    public static String saludo(String nombre, String paterno) {
        return String.format(SALUDO, nombre, paterno);
    }

    /**
     * Presentación de un importe o saldo: símbolo {@code $}, separador de miles y dos decimales ({@code 7000.00} →
     * {@code $7,000.00}). Es solo visual: lo que se envía al servidor no lleva símbolo ni separador. Un texto que no
     * es un decimal válido se devuelve tal cual.
     */
    public static String moneda(String valor) {
        try {
            DecimalFormat formato = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
            return "$" + formato.format(new BigDecimal(valor.trim()));
        } catch (NumberFormatException | NullPointerException e) {
            return valor;
        }
    }

    public static String movimientosDe(String cuenta) {
        return String.format(MOVIMIENTOS_DE, cuenta);
    }

    public static String cantidadMovimientos(int cantidad) {
        return String.format(CANTIDAD_MOVIMIENTOS, cantidad);
    }
}
