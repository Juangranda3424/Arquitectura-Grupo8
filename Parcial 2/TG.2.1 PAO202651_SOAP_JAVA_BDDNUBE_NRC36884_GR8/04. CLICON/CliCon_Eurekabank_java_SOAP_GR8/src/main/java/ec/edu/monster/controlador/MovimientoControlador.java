package ec.edu.monster.controlador;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.vista.MovimientoVista;
import ec.edu.monster.vista.Textos;
import java.util.ArrayList;
import java.util.List;

/** Consulta de movimientos de una cuenta; el servidor ya los entrega del más reciente al más antiguo. */
public class MovimientoControlador extends ControladorBase {

    private final MovimientoVista vista;
    private final MovimientoServicio servicio;

    public MovimientoControlador(MovimientoVista vista, MovimientoServicio servicio) {
        super(vista);
        this.vista = vista;
        this.servicio = servicio;
    }

    public Resultado consultar() {
        vista.mostrarTitulo(Textos.TITULO_MOVIMIENTOS);
        String cuenta = vista.pedirCodigoCuenta();
        if (vacio(cuenta)) {
            return campoObligatorio(Textos.CODIGO_CUENTA);
        }
        vista.mostrar(Textos.CONSULTANDO);
        try {
            RespuestaMovimientosDto r = servicio.consultar(cuenta);
            List<MovimientoDetalleDto> movimientos = r.getMovimientos();
            if (movimientos.isEmpty()) {
                vista.mostrar(Textos.SIN_MOVIMIENTOS);
            } else {
                mostrar(cuenta, movimientos);
            }
            vista.pausar();
            return Resultado.OPERACION_TERMINADA;
        } catch (ExcepcionServicio e) {
            return manejar(e);
        } catch (RuntimeException e) {
            return inesperado();
        }
    }

    private void mostrar(String cuenta, List<MovimientoDetalleDto> movimientos) {
        boolean hayReferencia = movimientos.stream().anyMatch(m -> !vacio(m.getCuentaReferencia()));
        List<String> titulos = new ArrayList<>(List.of(Textos.NUMERO, Textos.FECHA, Textos.TIPO, Textos.ACCION,
                Textos.IMPORTE, Textos.EMPLEADO_COLUMNA));
        if (hayReferencia) {
            titulos.add(Textos.CUENTA_REFERENCIA);
        }
        List<String[]> filas = new ArrayList<>();
        for (MovimientoDetalleDto m : movimientos) {
            String[] fila = new String[titulos.size()];
            fila[0] = m.getNumeroMovimiento();
            fila[1] = fecha(m.getFecha());
            fila[2] = m.getTipoMovimiento();
            fila[3] = accion(m.getAccion());
            fila[4] = Textos.moneda(m.getImporte());
            fila[5] = m.getEmpleadoNombre();
            if (hayReferencia) {
                fila[6] = vacio(m.getCuentaReferencia()) ? "" : m.getCuentaReferencia();
            }
            filas.add(fila);
        }
        vista.mostrarMovimientos(Textos.movimientosDe(cuenta), Textos.cantidadMovimientos(movimientos.size()),
                titulos.toArray(new String[0]), filas, 4);
    }

    /** {@code yyyy-MM-dd} (con o sin hora) a {@code dd/MM/yyyy}; si no tiene ese formato se deja tal cual. */
    static String fecha(String valor) {
        if (valor != null && valor.length() >= 10 && valor.charAt(4) == '-' && valor.charAt(7) == '-') {
            return valor.substring(8, 10) + "/" + valor.substring(5, 7) + "/" + valor.substring(0, 4);
        }
        return valor;
    }

    /** El servidor entrega la acción como texto de dominio; se muestra Ingreso/Salida. */
    static String accion(String valor) {
        if ("I".equalsIgnoreCase(valor) || "INGRESO".equalsIgnoreCase(valor)) {
            return Textos.ACCION_INGRESO;
        }
        if ("S".equalsIgnoreCase(valor) || "SALIDA".equalsIgnoreCase(valor)) {
            return Textos.ACCION_SALIDA;
        }
        return valor;
    }
}
