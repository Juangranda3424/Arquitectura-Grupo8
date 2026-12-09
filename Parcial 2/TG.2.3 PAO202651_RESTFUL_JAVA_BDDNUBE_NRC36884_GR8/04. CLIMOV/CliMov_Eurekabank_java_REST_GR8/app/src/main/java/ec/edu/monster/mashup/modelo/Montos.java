package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Presentación de importes: 2,500.00 (igual que el Mashup web). */
public final class Montos {

    private Montos() {
    }

    public static String formatear(BigDecimal valor) {
        return new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US)).format(valor);
    }
}
