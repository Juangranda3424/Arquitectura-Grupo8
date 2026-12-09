package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;

/** Datos de una agencia que se publican al navegador (ni más ni menos). */
public record AgenciaMapa(Long id, String codigo, String nombre, String direccion, String ciudad,
        String provincia, String telefono, String horario, String servicios,
        BigDecimal latitud, BigDecimal longitud) {
}
