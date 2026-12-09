package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.controlador.AutenticacionControlador;
import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.MovimientoControlador;
import ec.edu.monster.controlador.Resultado;
import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.AutenticacionVista;
import ec.edu.monster.vista.CuentaVista;
import ec.edu.monster.vista.MovimientoVista;
import java.util.ArrayList;
import java.util.List;

/**
 * Pruebas manuales de la capa de controladores (ejecutar con <i>Run File</i>). Las vistas y los servicios son
 * subclases que no usan teclado, pantalla ni red. Cada prueba replica un método JUnit del mismo nombre; el Javadoc
 * indica de cuál.
 */
public class PruebasControlador {

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de controlador", primera);
        PruebasControlador p = new PruebasControlador();

        v.ejecutar("sinUsuarioMuestraCampoObligatorioYNoLlamaAlServicio",
                p::sinUsuarioMuestraCampoObligatorioYNoLlamaAlServicio);
        v.ejecutar("unaSesionNoValidaDuranteElRetiroSeInformaSinMostrarErrorNiPausa",
                p::unaSesionNoValidaDuranteElRetiroSeInformaSinMostrarErrorNiPausa);
        v.ejecutar("losMovimientosSeMuestranConFechaYAccionLegiblesRespetandoElOrdenRecibido",
                p::losMovimientosSeMuestranConFechaYAccionLegiblesRespetandoElOrdenRecibido);
        return v;
    }

    /** Réplica de AutenticacionControladorTest.sinUsuarioMuestraCampoObligatorioYNoLlamaAlServicio */
    private void sinUsuarioMuestraCampoObligatorioYNoLlamaAlServicio() {
        List<String> pantalla = new ArrayList<>();
        List<String> llamadas = new ArrayList<>();
        AutenticacionVista vista = new AutenticacionVista() {
            @Override public int elegirInicio() { return 0; }
            @Override public void mostrarFormulario() { }
            @Override public String pedirUsuario() { return ""; }
            @Override public String pedirClave() { return "chicho"; }
            @Override public void mostrar(String mensaje) { pantalla.add(mensaje); }
            @Override public void mostrarError(String mensaje) { pantalla.add("error:" + mensaje); }
        };
        AutenticacionServicio servicio = new AutenticacionServicio(null, new Sesion()) {
            @Override public RespuestaLoginDto iniciarSesion(String usuario, String clave) {
                llamadas.add("iniciarSesion(" + usuario + "," + clave + ")");
                return new RespuestaLoginDto();
            }
        };
        AutenticacionControlador controlador = new AutenticacionControlador(vista, servicio);

        Resultado resultado = controlador.iniciar();

        igual(Resultado.SESION_NO_INICIADA, resultado);
        verdadero(llamadas.isEmpty(), "no se llamó al servicio");
        verdadero(pantalla.contains("error:El campo usuario es obligatorio"), "muestra el campo obligatorio");
    }

    /** Réplica de CuentaControladorTest.unaSesionNoValidaDuranteElRetiroSeInformaSinMostrarErrorNiPausa */
    private void unaSesionNoValidaDuranteElRetiroSeInformaSinMostrarErrorNiPausa() {
        List<String> pantalla = new ArrayList<>();
        int[] pausas = {0};
        ExcepcionServicio fallo = new ExcepcionServicio("AUTH-001", "Usuario o clave incorrectos");
        CuentaVista vista = new CuentaVista() {
            @Override public void mostrarTitulo(String titulo) { }
            @Override public String pedirCodigoCuenta() { return "00100001"; }
            @Override public String pedirImporte() { return "200.00"; }
            @Override public void mostrar(String mensaje) { pantalla.add(mensaje); }
            @Override public void mostrarError(String mensaje) { pantalla.add("error:" + mensaje); }
            @Override public void pausar() { pausas[0]++; }
        };
        CuentaServicio servicio = new CuentaServicio(null, new Sesion()) {
            @Override public RespuestaRetiroDto retirar(String codigoCuenta, String importe) {
                throw fallo;
            }
        };
        CuentaControlador controlador = new CuentaControlador(vista, servicio);

        Resultado resultado = controlador.retirar();

        igual(Resultado.SESION_INVALIDA, resultado);
        igual(0, pausas[0]);
        verdadero(pantalla.stream().noneMatch(l -> l.startsWith("error:")), "no muestra un error");
    }

    /** Réplica de MovimientoControladorTest.losMovimientosSeMuestranConFechaYAccionLegiblesRespetandoElOrdenRecibido */
    private void losMovimientosSeMuestranConFechaYAccionLegiblesRespetandoElOrdenRecibido() {
        List<String> pantalla = new ArrayList<>();
        List<String[]> filasMostradas = new ArrayList<>();
        String[][] columnasMostradas = new String[1][];
        MovimientoVista vista = new MovimientoVista() {
            @Override public void mostrarTitulo(String titulo) { }
            @Override public String pedirCodigoCuenta() { return "00200001"; }
            @Override public void mostrar(String mensaje) { pantalla.add(mensaje); }
            @Override public void pausar() { }
            @Override public void mostrarMovimientos(String encabezado, String cantidad, String[] columnas,
                    List<String[]> filas, int columnaDerecha) {
                pantalla.add(encabezado + "|" + cantidad);
                columnasMostradas[0] = columnas;
                filasMostradas.addAll(filas);
            }
        };
        List<MovimientoDetalleDto> movimientos = new ArrayList<>();
        movimientos.add(movimiento("16", "2022-03-15", "SALIDA", "00200002"));
        movimientos.add(movimiento("15", "2022-03-03", "INGRESO", null));
        MovimientoServicio servicio = new MovimientoServicio(null, new Sesion()) {
            @Override public RespuestaMovimientosDto consultar(String codigoCuenta) {
                RespuestaMovimientosDto r = new RespuestaMovimientosDto();
                r.getMovimientos().addAll(movimientos);
                return r;
            }
        };
        MovimientoControlador controlador = new MovimientoControlador(vista, servicio);

        controlador.consultar();

        verdadero(pantalla.contains("Movimientos de la cuenta 00200001|2 movimiento(s)"), "encabezado y contador");
        String[] columnas = columnasMostradas[0];
        igual("Cuenta de referencia", columnas[columnas.length - 1]);
        igual(List.of("16", "15/03/2022", "Transferencia", "Salida", "$200.00", "Romero Carlos Alberto", "00200002"),
                List.of(filasMostradas.get(0)));
        igual(List.of("15", "03/03/2022", "Transferencia", "Ingreso", "$200.00", "Romero Carlos Alberto", ""),
                List.of(filasMostradas.get(1)));
    }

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
}
