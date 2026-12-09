package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.MovimientoVista;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MovimientoControladorTest {

    private final List<String> pantalla = new ArrayList<>();
    private String[] columnasMostradas;
    private List<String[]> filasMostradas;
    private final List<MovimientoDetalleDto> movimientos = new ArrayList<>();

    private final MovimientoVista vista = new MovimientoVista() {
        @Override public void mostrarTitulo(String titulo) { }
        @Override public String pedirCodigoCuenta() { return "00200001"; }
        @Override public void mostrar(String mensaje) { pantalla.add(mensaje); }
        @Override public void pausar() { }
        @Override public void mostrarMovimientos(String encabezado, String cantidad, String[] columnas,
                List<String[]> filas, int columnaDerecha) {
            pantalla.add(encabezado + "|" + cantidad);
            columnasMostradas = columnas;
            filasMostradas = filas;
        }
    };

    private final MovimientoServicio servicio = new MovimientoServicio(null, new Sesion()) {
        @Override public RespuestaMovimientosDto consultar(String codigoCuenta) {
            RespuestaMovimientosDto r = new RespuestaMovimientosDto();
            r.getMovimientos().addAll(movimientos);
            return r;
        }
    };

    private final MovimientoControlador controlador = new MovimientoControlador(vista, servicio);

    private static MovimientoDetalleDto movimiento(String numero, String fecha, String accion, String referencia) {
        MovimientoDetalleDto m = new MovimientoDetalleDto();
        m.setNumeroMovimiento(numero);
        m.setFecha(fecha);
        m.setTipoMovimiento("Transferencia");
        m.setAccion(accion);
        m.setImporte("200.00");
        m.setEmpleadoNombre("Romero Carlos Alberto");
        m.setCuentaReferencia(referencia);
        return m;
    }

    @Test
    void unaCuentaSinMovimientosMuestraElMensajeYNoDibujaLaTabla() {
        Resultado resultado = controlador.consultar();

        assertEquals(Resultado.OPERACION_TERMINADA, resultado);
        assertTrue(pantalla.contains("La cuenta no tiene movimientos."));
        assertNull(filasMostradas);
    }

    @Test
    void losMovimientosSeMuestranConFechaYAccionLegiblesRespetandoElOrdenRecibido() {
        movimientos.add(movimiento("16", "2022-03-15", "SALIDA", "00200002"));
        movimientos.add(movimiento("15", "2022-03-03", "INGRESO", null));

        controlador.consultar();

        assertTrue(pantalla.contains("Movimientos de la cuenta 00200001|2 movimiento(s)"));
        assertEquals("Cuenta de referencia", columnasMostradas[columnasMostradas.length - 1]);
        assertArrayEquals(new String[] {"16", "15/03/2022", "Transferencia", "Salida", "$200.00",
                "Romero Carlos Alberto", "00200002"}, filasMostradas.get(0));
        assertArrayEquals(new String[] {"15", "03/03/2022", "Transferencia", "Ingreso", "$200.00",
                "Romero Carlos Alberto", ""}, filasMostradas.get(1));
    }
}
