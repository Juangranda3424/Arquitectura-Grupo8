package ec.edu.monster.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.edu.monster.db.AccesoDB;
import ec.edu.monster.db.CuentaRepositorio;
import ec.edu.monster.db.MovimientoRepositorio;
import ec.edu.monster.dto.MovimientoDetalleRespuesta;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Cuenta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MovimientoServicioTest {

    private static final Cuenta CUENTA = new Cuenta("00100001", "01", new BigDecimal("6900.00"),
            "ACTIVO", 7);

    @Mock
    private AccesoDB accesoDB;
    @Mock
    private Connection conexion;
    @Mock
    private AutenticacionServicio autenticacionServicio;
    @Mock
    private CuentaRepositorio cuentaRepositorio;
    @Mock
    private MovimientoRepositorio movimientoRepositorio;

    private MovimientoServicio servicio;

    @BeforeEach
    void preparar() throws Exception {
        servicio = new MovimientoServicio(accesoDB, autenticacionServicio, cuentaRepositorio,
                movimientoRepositorio);
        when(accesoDB.obtenerConexion()).thenReturn(conexion);
    }

    @Test
    void autenticaVerificaLaCuentaYDevuelveLosMovimientos() throws Exception {
        List<MovimientoDetalleRespuesta> lista = List.of();
        when(cuentaRepositorio.buscarPorCodigo(conexion, "00100001")).thenReturn(Optional.of(CUENTA));
        when(movimientoRepositorio.listarDetallePorCuenta(conexion, "00100001")).thenReturn(lista);

        List<MovimientoDetalleRespuesta> resultado =
                servicio.obtenerMovimientos("00100001", "cromero", "chicho");

        assertSame(lista, resultado);
        verify(autenticacionServicio).autenticar(conexion, "cromero", "chicho");
        verify(conexion).close();
    }

    @Test
    void unaCuentaInexistenteLanzaCta001YNoConsultaMovimientos() throws Exception {
        when(cuentaRepositorio.buscarPorCodigo(conexion, "99999999")).thenReturn(Optional.empty());

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                () -> servicio.obtenerMovimientos("99999999", "cromero", "chicho"));

        assertEquals(CodigoError.CTA_001, e.getError());
        verify(movimientoRepositorio, never()).listarDetallePorCuenta(conexion, "99999999");
        verify(conexion).close();
    }

    @Test
    void conCredencialesInvalidasNoSeConsultaNada() throws Exception {
        when(autenticacionServicio.autenticar(conexion, "cromero", "mal"))
                .thenThrow(new ExcepcionMonster(CodigoError.AUTH_001));

        ExcepcionMonster e = assertThrows(ExcepcionMonster.class,
                () -> servicio.obtenerMovimientos("00100001", "cromero", "mal"));

        assertEquals(CodigoError.AUTH_001, e.getError());
        verify(cuentaRepositorio, never()).buscarPorCodigo(conexion, "00100001");
        verify(conexion).close();
    }
}
