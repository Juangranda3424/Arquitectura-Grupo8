package ec.edu.monster.mashup.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Tasa de referencia obtenida de un proveedor externo. */
public record TasaCambio(String base, String destino, BigDecimal tasa, LocalDate fecha) {
}
