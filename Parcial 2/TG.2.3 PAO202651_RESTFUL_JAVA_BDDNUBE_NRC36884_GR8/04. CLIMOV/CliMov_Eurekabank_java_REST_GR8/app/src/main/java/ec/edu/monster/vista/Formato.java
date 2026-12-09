package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Presentación de los datos del servidor (ESPECIFICACION_CLIENTES.md §8.4). Solo se aplica al mostrar: los servicios y
 * los DTO siguen con el texto del contrato. Un texto que no se puede interpretar se devuelve tal cual.
 */
public final class Formato {

    private Formato() {
    }

    /** {@code 1250.5} → {@code $1,250.50}. */
    public static String moneda(String importe) {
        if (importe == null || importe.trim().isEmpty()) {
            return "";
        }
        try {
            BigDecimal valor = new BigDecimal(importe.trim());
            String texto = String.format(Locale.US, "%,.2f", valor.abs());
            return (valor.signum() < 0 ? "-$" : "$") + texto;
        } catch (NumberFormatException e) {
            return importe;
        }
    }

    /** {@code 250} → {@code +$250.00} (suma) o {@code -$250.00} (resta). */
    public static String monedaConSigno(String importe, boolean suma) {
        String formateado = moneda(importe);
        if (formateado.isEmpty() || formateado.startsWith("-")) {
            return formateado;
        }
        return (suma ? "+" : "-") + formateado;
    }

    /** {@code 2026-10-26} → {@code 26/10/2026}. */
    public static String fecha(String iso) {
        if (iso != null && iso.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
        }
        return iso == null ? "" : iso;
    }

    /** {@code INGRESO} → {@code Ingreso}; {@code SALIDA} → {@code Salida}. */
    public static String accion(String accion) {
        if ("INGRESO".equalsIgnoreCase(accion)) {
            return Textos.ACCION_INGRESO;
        }
        if ("SALIDA".equalsIgnoreCase(accion)) {
            return Textos.ACCION_SALIDA;
        }
        return accion == null ? "" : accion;
    }
}
