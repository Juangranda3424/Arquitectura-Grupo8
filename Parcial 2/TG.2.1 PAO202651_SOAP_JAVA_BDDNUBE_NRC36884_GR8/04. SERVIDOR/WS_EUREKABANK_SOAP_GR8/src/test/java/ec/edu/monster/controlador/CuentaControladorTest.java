package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.dto.OperacionCuentaRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.dto.TransferenciaRespuesta;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.servicios.CuentaServicio;
import java.math.BigDecimal;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CuentaControladorTest {

    private static final OperacionCuentaRespuesta OPERACION = new OperacionCuentaRespuesta(
            "00100001", new BigDecimal("100.50"), new BigDecimal("6900.00"), new BigDecimal("7000.50"), 8);

    @Mock
    private CuentaServicio servicio;

    private CuentaControlador controlador;

    @BeforeEach
    void preparar() {
        controlador = new CuentaControlador(servicio);
    }

    // ------------------------------------------------------------------ depósito

    @Test
    void depositarConvierteElImporteYDelegaConLosValoresRecortados() throws Exception {
        when(servicio.depositar("00100001", new BigDecimal("100.50"), "cromero", "chicho"))
                .thenReturn(OPERACION);

        Resultado<OperacionCuentaRespuesta> resultado =
                controlador.depositar(" 00100001 ", " 100.50 ", " cromero ", " chicho ");

        assertEquals(Resultado.Estado.OK, resultado.estado());
        assertEquals(OPERACION, resultado.datos());
    }

    @ParameterizedTest
    @ValueSource(strings = {"-5", "0", "10,5", "abc", "10.999", "12345678901", ""})
    void depositarRechazaUnImporteInvalidoSinLlamarAlServicio(String importe) {
        Resultado<OperacionCuentaRespuesta> resultado =
                controlador.depositar("00100001", importe, "cromero", "chicho");

        assertEquals("DATA-001", resultado.codigo());
        verifyNoInteractions(servicio);
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "0010000A", "001000012", ""})
    void depositarRechazaUnCodigoDeCuentaInvalidoSinLlamarAlServicio(String cuenta) {
        Resultado<OperacionCuentaRespuesta> resultado =
                controlador.depositar(cuenta, "100", "cromero", "chicho");

        assertEquals("DATA-001", resultado.codigo());
        verifyNoInteractions(servicio);
    }

    @Test
    void depositarRechazaLasCredencialesDeEmpleadoVaciasSinLlamarAlServicio() {
        assertEquals("DATA-001", controlador.depositar("00100001", "100", "", "chicho").codigo());
        assertEquals("DATA-001", controlador.depositar("00100001", "100", "cromero", null).codigo());
        verifyNoInteractions(servicio);
    }

    // ------------------------------------------------------------------ retiro

    @Test
    void retirarDelegaConLaClaveDeLaCuenta() throws Exception {
        when(servicio.retirar("00100001", new BigDecimal("50"), "cromero", "chicho"))
                .thenReturn(OPERACION);

        Resultado<OperacionCuentaRespuesta> resultado =
                controlador.retirar("00100001", "50", "cromero", "chicho");

        assertEquals(Resultado.Estado.OK, resultado.estado());
    }

    // ------------------------------------------------------------------ transferencia

    @Test
    void transferirDelegaConLasDosCuentas() throws Exception {
        TransferenciaRespuesta respuesta = new TransferenciaRespuesta("00200001", "00200002",
                new BigDecimal("200"), new BigDecimal("7000.00"), new BigDecimal("6800.00"),
                new BigDecimal("6800.00"), new BigDecimal("7000.00"), 16, 4);
        when(servicio.transferir("00200001", "00200002", new BigDecimal("200"),
                "cromero", "chicho")).thenReturn(respuesta);

        Resultado<TransferenciaRespuesta> resultado = controlador.transferir("00200001",
                "00200002", "200", "cromero", "chicho");

        assertEquals(respuesta, resultado.datos());
    }

    @Test
    void transferirRechazaUnaCuentaDestinoInvalidaSinLlamarAlServicio() {
        Resultado<TransferenciaRespuesta> resultado = controlador.transferir("00200001", "abc",
                "200", "cromero", "chicho");

        assertEquals("DATA-001", resultado.codigo());
        verifyNoInteractions(servicio);
    }

    // ------------------------------------------------------------------ errores del servicio

    @Test
    void unaExcepcionDeNegocioDelServicioSeConvierteEnResultadoDeError() throws Exception {
        when(servicio.retirar("00100001", new BigDecimal("99999999"), "cromero", "chicho"))
                .thenThrow(new ExcepcionMonster(CodigoError.CTA_004));

        Resultado<OperacionCuentaRespuesta> resultado =
                controlador.retirar("00100001", "99999999", "cromero", "chicho");

        assertEquals("CTA-004", resultado.codigo());
        assertEquals(CodigoError.CTA_004.getMensaje(), resultado.mensaje());
        verify(servicio).retirar("00100001", new BigDecimal("99999999"), "cromero", "chicho");
    }

    @Test
    void unErrorTecnicoDelServicioSeConvierteEnErr500SinDetalles() throws Exception {
        when(servicio.depositar("00100001", new BigDecimal("100"), "cromero", "chicho"))
                .thenThrow(new SQLException("Communications link failure en 127.0.0.1:3306"));

        Resultado<OperacionCuentaRespuesta> resultado =
                controlador.depositar("00100001", "100", "cromero", "chicho");

        assertEquals("ERR-500", resultado.codigo());
        assertEquals(CodigoError.ERR_500.getMensaje(), resultado.mensaje());
    }
}
