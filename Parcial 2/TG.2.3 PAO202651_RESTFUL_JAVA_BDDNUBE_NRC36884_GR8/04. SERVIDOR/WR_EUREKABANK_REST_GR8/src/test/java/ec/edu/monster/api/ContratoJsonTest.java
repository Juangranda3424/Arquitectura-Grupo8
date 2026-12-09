package ec.edu.monster.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ec.edu.monster.api.contrato.MovimientoDetalle;
import ec.edu.monster.api.contrato.RespuestaDeposito;
import ec.edu.monster.api.contrato.RespuestaMovimientos;
import ec.edu.monster.api.contrato.RespuestaRetiro;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import org.junit.jupiter.api.Test;

/** Forma exacta del JSON que produce JSON-B para los tipos de contrato (D4). */
class ContratoJsonTest {

    private final Jsonb jsonb = JsonbBuilder.create();

    @Test
    void laEnvolturaSaleAntesDeLosCamposPropiosYEnElOrdenDelContrato() {
        RespuestaDeposito r = new RespuestaDeposito();
        r.aplicarEnvoltura("OK", "200", "Operación exitosa");
        r.cargarDatos("00100001", "100.50", "7000.00", "7100.50", "17");

        assertEquals("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
                + "\"codigoCuenta\":\"00100001\",\"importe\":\"100.50\",\"saldoAnterior\":\"7000.00\","
                + "\"saldoNuevo\":\"7100.50\",\"numeroMovimiento\":\"17\"}", jsonb.toJson(r));
    }

    @Test
    void enUnErrorLosCamposPropiosSeOmiten() {
        RespuestaRetiro r = new RespuestaRetiro();
        r.aplicarEnvoltura("ERROR", "CTA-004", "Saldo insuficiente");

        assertEquals("{\"estado\":\"ERROR\",\"codigo\":\"CTA-004\",\"mensaje\":\"Saldo insuficiente\"}",
                jsonb.toJson(r));
    }

    @Test
    void laListaDeMovimientosLlegaVaciaNuncaAusente() {
        RespuestaMovimientos r = new RespuestaMovimientos();
        r.aplicarEnvoltura("ERROR", "CTA-001", "La cuenta no existe");

        assertEquals("{\"estado\":\"ERROR\",\"codigo\":\"CTA-001\",\"mensaje\":\"La cuenta no existe\","
                + "\"movimientos\":[]}", jsonb.toJson(r));
    }

    @Test
    void laCuentaDeReferenciaSoloApareceSiExiste() {
        RespuestaMovimientos r = new RespuestaMovimientos();
        r.aplicarEnvoltura("OK", "200", "Operación exitosa");
        r.getMovimientos().add(new MovimientoDetalle("00100001", "3", "2022-01-05", "003", "Depósito",
                "100.00", "Carlos Romero", null));

        assertEquals("{\"estado\":\"OK\",\"codigo\":\"200\",\"mensaje\":\"Operación exitosa\","
                + "\"movimientos\":[{\"codigoCuenta\":\"00100001\",\"numeroMovimiento\":\"3\","
                + "\"fecha\":\"2022-01-05\",\"tipoMovimiento\":\"003\",\"accion\":\"Depósito\","
                + "\"importe\":\"100.00\",\"empleadoNombre\":\"Carlos Romero\"}]}", jsonb.toJson(r));
    }
}
