package ec.edu.monster.mashup.ws;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.mashup.dto.DatosMashup;
import ec.edu.monster.mashup.ws.contrato.ContratoMashup;
import java.util.List;
import org.junit.jupiter.api.Test;

class MashupMapeadorTest {

    @Test
    void laSesionExitosaCopiaLaEnvolturaYLosDatos() {
        ContratoMashup.RespuestaSesion r = MashupMapeador.aRespuestaSesion(
                Resultado.exito(new DatosMashup.Sesion("1", "Monster", "CLIENTE")));

        assertEquals("OK", r.getEstado());
        assertEquals("200", r.getCodigo());
        assertEquals("1", r.getClienteId());
        assertEquals("Monster", r.getNombre());
        assertEquals("CLIENTE", r.getRol());
    }

    @Test
    void unErrorOmiteLosCamposPropiosYDejaSoloLaEnvoltura() {
        ContratoMashup.RespuestaOperacion r = MashupMapeador.aRespuestaOperacion(
                Resultado.error("MSH-002", "Saldo insuficiente"));

        assertEquals("ERROR", r.getEstado());
        assertEquals("MSH-002", r.getCodigo());
        assertEquals("Saldo insuficiente", r.getMensaje());
        assertNull(r.getSaldoNuevo());
    }

    @Test
    void unErrorEnUnaListaLaDejaVaciaNuncaNula() {
        ContratoMashup.RespuestaCuentas r = MashupMapeador.aRespuestaCuentas(
                Resultado.error("PERM-001", "No tiene permiso para esta operación"));

        assertEquals("ERROR", r.getEstado());
        assertTrue(r.getCuentas().isEmpty());
    }

    @Test
    void elEstadoDeUnaCuentaSePublicaComoEstadoCuenta() {
        ContratoMashup.RespuestaCuentas r = MashupMapeador.aRespuestaCuentas(Resultado.exito(List.of(
                new DatosMashup.Cuenta("1", "22000012345", "AHORROS", "2500.00", "USD", "ACTIVA"))));

        ContratoMashup.Cuenta c = r.getCuentas().get(0);
        assertEquals("ACTIVA", c.getEstadoCuenta());
        assertEquals("2500.00", c.getSaldo());
    }

    @Test
    void elCodigoDeUnaAgenciaSePublicaComoCodigoAgencia() {
        ContratoMashup.RespuestaAgencias r = MashupMapeador.aRespuestaAgencias(Resultado.exito(List.of(
                new DatosMashup.Agencia("1", "AGE001", "Centro", "Calle 1", "Quito", "Pichincha",
                        "022", "8-17", "Cajero", "-0.2", "-78.4"))));

        assertEquals("AGE001", r.getAgencias().get(0).getCodigoAgencia());
    }

    @Test
    void elComprobanteAplanaLosDatosYUsaEstadoPago() {
        ContratoMashup.RespuestaPago r = MashupMapeador.aRespuestaPago(Resultado.exito(
                new DatosMashup.Pago("EB-1", "Juan", "Super", "45.50", "USD", "22000012345",
                        "CONFIRMADO", "2026-12-01T10:00:00")));

        assertEquals("EB-1", r.getReferencia());
        assertEquals("CONFIRMADO", r.getEstadoPago());
        assertEquals("45.50", r.getImporte());
    }

    @Test
    void elQrLlevaLaImagenEnBase64() {
        ContratoMashup.RespuestaQr r = MashupMapeador.aRespuestaQr(Resultado.exito(
                new DatosMashup.Qr("7", "EUREKABANK|PAY|abc", "UE5H")));

        assertEquals("UE5H", r.getImagenBase64());
        assertEquals("EUREKABANK|PAY|abc", r.getContenido());
    }
}
