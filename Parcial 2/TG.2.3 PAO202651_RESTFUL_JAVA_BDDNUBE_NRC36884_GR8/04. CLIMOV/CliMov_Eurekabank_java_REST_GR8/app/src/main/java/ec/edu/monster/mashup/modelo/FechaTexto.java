package ec.edu.monster.mashup.modelo;

/**
 * Fechas del servidor (ISO-8601: {@code 2026-12-01T16:49:06} y {@code 2026-12-01}) a texto de pantalla. Opera sobre el
 * texto, sin {@code java.time}: con {@code minSdk} 24 no está disponible sin desugaring.
 */
public final class FechaTexto {

    private FechaTexto() {
    }

    /** {@code 01/12/2026}. */
    public static String fecha(String iso) {
        return dmy(iso);
    }

    /** {@code 01/12/2026 16:49}. */
    public static String fechaHora(String iso) {
        return dmy(iso) + " " + hora(iso, false);
    }

    /** {@code 01/12/2026 16:49:06}. */
    public static String fechaHoraSegundos(String iso) {
        return dmy(iso) + " " + hora(iso, true);
    }

    private static String dmy(String iso) {
        if (iso == null || iso.length() < 10 || iso.charAt(4) != '-' || iso.charAt(7) != '-') {
            throw new IllegalArgumentException("Fecha no válida: " + iso);
        }
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
    }

    private static String hora(String iso, boolean segundos) {
        if (iso.length() < 16 || iso.charAt(10) != 'T') {
            throw new IllegalArgumentException("Fecha y hora no válidas: " + iso);
        }
        int fin = segundos && iso.length() >= 19 ? 19 : 16;
        return iso.substring(11, fin);
    }
}
