package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.servicios.MovimientoServicio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovimientoControladorTest {

    @Mock
    private MovimientoServicio servicio;

    private MovimientoControlador controlador;

    @BeforeEach
    void preparar() {
        controlador = new MovimientoControlador(servicio);
    }

    @Test
    void obtenerMovimientosDelegaConLosValoresRecortados() throws Exception {
        List<MovimientoDetalleRespuesta> lista = List.of(new MovimientoDetalleRespuesta("00100001", 8,
                LocalDate.of(2026, 10, 26), "Deposito", "INGRESO", new BigDecimal("100.00"),
                "Romero Carlos Alberto", null));
        when(servicio.obtenerMovimientos("00100001", "cromero", "chicho")).thenReturn(lista);

        Resultado<List<MovimientoDetalleRespuesta>> resultado =
                controlador.obtenerMovimientos(" 00100001 ", " cromero ", " chicho ");

        assertEquals(Resultado.Estado.OK, resultado.estado());
        assertEquals(lista, resultado.datos());
    }

    @Test
    void obtenerMovimientosRechazaUnCodigoDeCuentaInvalidoSinLlamarAlServicio() {
        Resultado<List<MovimientoDetalleRespuesta>> resultado =
                controlador.obtenerMovimientos("123", "cromero", "chicho");

        assertEquals("DATA-001", resultado.codigo());
        verifyNoInteractions(servicio);
    }

    @Test
    void obtenerMovimientosRechazaLasCredencialesVaciasSinLlamarAlServicio() {
        assertEquals("DATA-001", controlador.obtenerMovimientos("00100001", "", "chicho").codigo());
        assertEquals("DATA-001", controlador.obtenerMovimientos("00100001", "cromero", "  ").codigo());
        verifyNoInteractions(servicio);
    }

    @Test
    void unaCuentaInexistenteSeConvierteEnResultadoDeErrorSinDatos() throws Exception {
        when(servicio.obtenerMovimientos("99999999", "cromero", "chicho"))
                .thenThrow(new ExcepcionMonster(CodigoError.CTA_001));

        Resultado<List<MovimientoDetalleRespuesta>> resultado =
                controlador.obtenerMovimientos("99999999", "cromero", "chicho");

        assertEquals("CTA-001", resultado.codigo());
        assertEquals(null, resultado.datos());
    }
}
