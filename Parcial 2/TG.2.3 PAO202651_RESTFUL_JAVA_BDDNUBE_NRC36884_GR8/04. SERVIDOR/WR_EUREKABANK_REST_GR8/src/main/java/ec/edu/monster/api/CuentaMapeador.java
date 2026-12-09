package ec.edu.monster.api;

import ec.edu.monster.api.contrato.RespuestaDeposito;
import ec.edu.monster.api.contrato.RespuestaRetiro;
import ec.edu.monster.api.contrato.RespuestaTransferencia;
import ec.edu.monster.dto.OperacionCuentaRespuesta;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.dto.TransferenciaRespuesta;

/**
 * Convierte los Resultado de depósito, retiro y transferencia en tipos de contrato.
 */
public final class CuentaMapeador {

    private CuentaMapeador() {
    }

    public static RespuestaDeposito aRespuestaDeposito(Resultado<OperacionCuentaRespuesta> resultado) {
        RespuestaDeposito respuesta = new RespuestaDeposito();
        cargar(respuesta, resultado);
        return respuesta;
    }

    public static RespuestaRetiro aRespuestaRetiro(Resultado<OperacionCuentaRespuesta> resultado) {
        RespuestaRetiro respuesta = new RespuestaRetiro();
        cargar(respuesta, resultado);
        return respuesta;
    }

    public static RespuestaTransferencia aRespuestaTransferencia(
            Resultado<TransferenciaRespuesta> resultado) {
        RespuestaTransferencia respuesta = new RespuestaTransferencia();
        respuesta.aplicarEnvoltura(resultado.estado().name(), resultado.codigo(), resultado.mensaje());
        TransferenciaRespuesta datos = resultado.datos();
        if (datos != null) {
            respuesta.cargarDatos(datos.cuentaOrigen(), datos.cuentaDestino(),
                    ConversorTexto.decimal(datos.importe()),
                    ConversorTexto.decimal(datos.saldoAnteriorOrigen()),
                    ConversorTexto.decimal(datos.saldoNuevoOrigen()),
                    ConversorTexto.decimal(datos.saldoAnteriorDestino()),
                    ConversorTexto.decimal(datos.saldoNuevoDestino()),
                    ConversorTexto.entero(datos.numeroMovimientoOrigen()),
                    ConversorTexto.entero(datos.numeroMovimientoDestino()));
        }
        return respuesta;
    }

    private static void cargar(RespuestaDeposito respuesta, Resultado<OperacionCuentaRespuesta> resultado) {
        respuesta.aplicarEnvoltura(resultado.estado().name(), resultado.codigo(), resultado.mensaje());
        OperacionCuentaRespuesta datos = resultado.datos();
        if (datos != null) {
            respuesta.cargarDatos(datos.codigoCuenta(), ConversorTexto.decimal(datos.importe()),
                    ConversorTexto.decimal(datos.saldoAnterior()), ConversorTexto.decimal(datos.saldoNuevo()),
                    ConversorTexto.entero(datos.numeroMovimiento()));
        }
    }
}
