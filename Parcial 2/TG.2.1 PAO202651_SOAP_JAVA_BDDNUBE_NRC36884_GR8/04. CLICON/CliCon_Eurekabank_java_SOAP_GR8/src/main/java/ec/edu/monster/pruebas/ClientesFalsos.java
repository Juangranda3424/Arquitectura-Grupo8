package ec.edu.monster.pruebas;

import ec.edu.monster.dto.MovimientoDetalleDto;
import ec.edu.monster.dto.RespuestaBaseDto;
import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.ws.AutenticacionCliente;
import ec.edu.monster.ws.ReporteCliente;
import ec.edu.monster.ws.TransaccionCliente;
import java.util.ArrayList;
import java.util.List;

/**
 * Dobles de las interfaces del cliente SOAP para las pruebas manuales: no abren ninguna conexión, devuelven la
 * respuesta que la prueba prepara y registran cada llamada como {@code operacion(arg1,arg2,…)}. Si la prueba deja un
 * {@code fallo}, lo lanzan.
 */
public final class ClientesFalsos {

    private ClientesFalsos() {
    }

    // ------------------------------------------------------------------ respuestas

    public static <R extends RespuestaBaseDto> R ok(R respuesta) {
        respuesta.setEstado("OK");
        respuesta.setCodigo("200");
        respuesta.setMensaje("Operación exitosa");
        return respuesta;
    }

    public static <R extends RespuestaBaseDto> R error(R respuesta, String codigo, String mensaje) {
        respuesta.setEstado("ERROR");
        respuesta.setCodigo(codigo);
        respuesta.setMensaje(mensaje);
        return respuesta;
    }

    public static RespuestaLoginDto loginOk() {
        RespuestaLoginDto r = ok(new RespuestaLoginDto());
        r.setCodigoEmpleado("0001");
        r.setNombre("Carlos Alberto");
        r.setPaterno("Romero");
        r.setMaterno("Castillo");
        r.setUsuario("cromero");
        return r;
    }

    public static RespuestaDepositoDto depositoOk() {
        RespuestaDepositoDto r = ok(new RespuestaDepositoDto());
        r.setCodigoCuenta("00100001");
        r.setImporte("100.50");
        r.setSaldoAnterior("6900.00");
        r.setSaldoNuevo("7000.50");
        r.setNumeroMovimiento("8");
        return r;
    }

    public static RespuestaRetiroDto retiroOk() {
        RespuestaRetiroDto r = ok(new RespuestaRetiroDto());
        r.setCodigoCuenta("00100001");
        r.setImporte("50.00");
        r.setSaldoAnterior("7000.00");
        r.setSaldoNuevo("6950.00");
        r.setNumeroMovimiento("9");
        return r;
    }

    public static RespuestaTransferenciaDto transferenciaOk() {
        RespuestaTransferenciaDto r = ok(new RespuestaTransferenciaDto());
        r.setCuentaOrigen("00200001");
        r.setCuentaDestino("00200002");
        r.setImporte("200.00");
        r.setSaldoAnteriorOrigen("7000.00");
        r.setSaldoNuevoOrigen("6800.00");
        r.setSaldoAnteriorDestino("6800.00");
        r.setSaldoNuevoDestino("7000.00");
        r.setNumeroMovimientoOrigen("16");
        r.setNumeroMovimientoDestino("4");
        return r;
    }

    public static MovimientoDetalleDto movimiento(String numero, String fecha, String tipo, String accion,
            String importe, String cuentaReferencia) {
        MovimientoDetalleDto m = new MovimientoDetalleDto();
        m.setCodigoCuenta("00200001");
        m.setNumeroMovimiento(numero);
        m.setFecha(fecha);
        m.setTipoMovimiento(tipo);
        m.setAccion(accion);
        m.setImporte(importe);
        m.setEmpleadoNombre("Romero Carlos Alberto");
        m.setCuentaReferencia(cuentaReferencia);
        return m;
    }

    // ------------------------------------------------------------------ dobles

    public static final class AutenticacionFalsa implements AutenticacionCliente {
        public final List<String> llamadas = new ArrayList<>();
        public RespuestaLoginDto respuesta = loginOk();
        public RuntimeException fallo;

        @Override
        public RespuestaLoginDto login(String usuario, String clave) {
            llamadas.add("login(" + usuario + "," + clave + ")");
            if (fallo != null) {
                throw fallo;
            }
            return respuesta;
        }
    }

    public static final class TransaccionFalsa implements TransaccionCliente {
        public final List<String> llamadas = new ArrayList<>();
        public RespuestaDepositoDto deposito = depositoOk();
        public RespuestaRetiroDto retiro = retiroOk();
        public RespuestaTransferenciaDto transferencia = transferenciaOk();
        public RuntimeException fallo;

        @Override
        public RespuestaDepositoDto realizarDeposito(String codigoCuenta, String importe, String usuarioEmpleado,
                String claveEmpleado) {
            llamadas.add("realizarDeposito(" + codigoCuenta + "," + importe + "," + usuarioEmpleado + ","
                    + claveEmpleado + ")");
            if (fallo != null) {
                throw fallo;
            }
            return deposito;
        }

        @Override
        public RespuestaRetiroDto realizarRetiro(String codigoCuenta, String importe, String usuarioEmpleado,
                String claveEmpleado) {
            llamadas.add("realizarRetiro(" + codigoCuenta + "," + importe + "," + usuarioEmpleado + ","
                    + claveEmpleado + ")");
            if (fallo != null) {
                throw fallo;
            }
            return retiro;
        }

        @Override
        public RespuestaTransferenciaDto realizarTransferencia(String cuentaOrigen, String cuentaDestino,
                String importe, String usuarioEmpleado, String claveEmpleado) {
            llamadas.add("realizarTransferencia(" + cuentaOrigen + "," + cuentaDestino + "," + importe + ","
                    + usuarioEmpleado + "," + claveEmpleado + ")");
            if (fallo != null) {
                throw fallo;
            }
            return transferencia;
        }
    }

    public static final class ReporteFalso implements ReporteCliente {
        public final List<String> llamadas = new ArrayList<>();
        public RespuestaMovimientosDto respuesta = ok(new RespuestaMovimientosDto());
        public RuntimeException fallo;

        @Override
        public RespuestaMovimientosDto obtenerMovimientos(String codigoCuenta, String usuarioEmpleado,
                String claveEmpleado) {
            llamadas.add("obtenerMovimientos(" + codigoCuenta + "," + usuarioEmpleado + "," + claveEmpleado + ")");
            if (fallo != null) {
                throw fallo;
            }
            return respuesta;
        }
    }
}
