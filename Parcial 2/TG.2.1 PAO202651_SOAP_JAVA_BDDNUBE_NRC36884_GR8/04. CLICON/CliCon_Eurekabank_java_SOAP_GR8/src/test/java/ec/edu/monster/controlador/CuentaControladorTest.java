package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.vista.CuentaVista;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CuentaControladorTest {

    private final List<String> pantalla = new ArrayList<>();
    private int pausas;
    private List<String> lineasResultado;
    private ExcepcionServicio fallo;

    private final CuentaVista vista = new CuentaVista() {
        @Override public void mostrarTitulo(String titulo) { }
        @Override public String pedirCodigoCuenta() { return "00100001"; }
        @Override public String pedirCuentaOrigen() { return "00200001"; }
        @Override public String pedirCuentaDestino() { return "00200002"; }
        @Override public String pedirImporte() { return "200.00"; }
        @Override public void mostrar(String mensaje) { pantalla.add(mensaje); }
        @Override public void mostrarError(String mensaje) { pantalla.add("error:" + mensaje); }
        @Override public void mostrarResultado(String mensaje, List<String> lineas) {
            pantalla.add("exito:" + mensaje);
            lineasResultado = lineas;
        }
        @Override public void pausar() { pausas++; }
    };

    private final CuentaServicio servicio = new CuentaServicio(null, new Sesion()) {
        @Override public RespuestaRetiroDto retirar(String codigoCuenta, String importe) {
            throw fallo;
        }

        @Override public RespuestaTransferenciaDto transferir(String origen, String destino, String importe) {
            RespuestaTransferenciaDto r = new RespuestaTransferenciaDto();
            r.setCuentaOrigen(origen);
            r.setCuentaDestino(destino);
            r.setImporte(importe);
            r.setSaldoAnteriorOrigen("7000.00");
            r.setSaldoNuevoOrigen("6800.00");
            r.setNumeroMovimientoOrigen("16");
            r.setSaldoAnteriorDestino("6800.00");
            r.setSaldoNuevoDestino("7000.00");
            r.setNumeroMovimientoDestino("4");
            return r;
        }
    };

    private final CuentaControlador controlador = new CuentaControlador(vista, servicio);

    @Test
    void laTransferenciaExitosaMuestraElImporteUnaVezYLosBloquesDeCadaCuentaYPausa() {
        Resultado resultado = controlador.transferir();

        assertEquals(Resultado.OPERACION_TERMINADA, resultado);
        assertTrue(pantalla.contains("exito:Transferencia realizada correctamente"));
        assertEquals(1, lineasResultado.stream().filter(l -> l.startsWith("Importe")).count());
        assertTrue(lineasResultado.contains("Cuenta de origen: 00200001"));
        assertTrue(lineasResultado.contains("  Saldo nuevo: $7,000.00"));
        assertTrue(lineasResultado.contains("Cuenta de destino: 00200002"));
        assertEquals(1, pausas);
    }

    @Test
    void unaSesionNoValidaDuranteElRetiroSeInformaSinMostrarErrorNiPausa() {
        fallo = new ExcepcionServicio("AUTH-001", "Usuario o clave incorrectos");

        Resultado resultado = controlador.retirar();

        assertEquals(Resultado.SESION_INVALIDA, resultado);
        assertEquals(0, pausas);
        assertTrue(pantalla.stream().noneMatch(l -> l.startsWith("error:")));
    }
}
