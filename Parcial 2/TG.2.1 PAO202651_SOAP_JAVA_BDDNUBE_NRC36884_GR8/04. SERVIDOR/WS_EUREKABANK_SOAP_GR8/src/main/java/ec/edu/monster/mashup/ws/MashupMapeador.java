package ec.edu.monster.mashup.ws;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.mashup.dto.DatosMashup;
import ec.edu.monster.mashup.ws.contrato.ContratoMashup;
import ec.edu.monster.ws.contrato.RespuestaBase;
import java.util.List;

/**
 * Convierte el Resultado neutral del controlador del Mashup en los tipos del contrato SOAP: copia la
 * envoltura y, solo si hubo éxito, los datos (ya viajan como texto). En un error los campos propios se
 * omiten y las listas quedan vacías.
 */
public final class MashupMapeador {

    private MashupMapeador() {
    }

    private static <R extends RespuestaBase> R envolver(R respuesta, Resultado<?> resultado) {
        respuesta.aplicarEnvoltura(resultado.estado().name(), resultado.codigo(), resultado.mensaje());
        return respuesta;
    }

    public static ContratoMashup.RespuestaSesion aRespuestaSesion(Resultado<DatosMashup.Sesion> resultado) {
        ContratoMashup.RespuestaSesion respuesta = envolver(new ContratoMashup.RespuestaSesion(), resultado);
        DatosMashup.Sesion d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.clienteId(), d.nombre(), d.rol());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaPerfil aRespuestaPerfil(Resultado<DatosMashup.Perfil> resultado) {
        ContratoMashup.RespuestaPerfil respuesta = envolver(new ContratoMashup.RespuestaPerfil(), resultado);
        DatosMashup.Perfil d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.nombreCompleto(), d.identificacion(), d.correo(), d.telefono());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaOperacion aRespuestaOperacion(Resultado<DatosMashup.Operacion> resultado) {
        ContratoMashup.RespuestaOperacion respuesta = envolver(new ContratoMashup.RespuestaOperacion(), resultado);
        DatosMashup.Operacion d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.tipo(), d.valor(), d.saldoAnterior(), d.saldoNuevo(), d.numeroCuenta(), d.moneda());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaConversion aRespuestaConversion(Resultado<DatosMashup.Conversion> resultado) {
        ContratoMashup.RespuestaConversion respuesta = envolver(new ContratoMashup.RespuestaConversion(), resultado);
        DatosMashup.Conversion d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.importe(), d.origen(), d.destino(), d.tasa(), d.fecha(), d.resultado());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaQr aRespuestaQr(Resultado<DatosMashup.Qr> resultado) {
        ContratoMashup.RespuestaQr respuesta = envolver(new ContratoMashup.RespuestaQr(), resultado);
        DatosMashup.Qr d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.idQR(), d.contenido(), d.imagenBase64());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaDatosComercio aRespuestaDatosComercio(Resultado<DatosMashup.DatosComercio> resultado) {
        ContratoMashup.RespuestaDatosComercio respuesta = envolver(new ContratoMashup.RespuestaDatosComercio(), resultado);
        DatosMashup.DatosComercio d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.nombre(), d.ruc(), d.direccion());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaReferencia aRespuestaReferencia(Resultado<DatosMashup.Referencia> resultado) {
        ContratoMashup.RespuestaReferencia respuesta = envolver(new ContratoMashup.RespuestaReferencia(), resultado);
        DatosMashup.Referencia d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.referencia());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaPago aRespuestaPago(Resultado<DatosMashup.Pago> resultado) {
        ContratoMashup.RespuestaPago respuesta = envolver(new ContratoMashup.RespuestaPago(), resultado);
        DatosMashup.Pago d = resultado.datos();
        if (d != null) {
            respuesta.cargarDatos(d.referencia(), d.cliente(), d.comercio(), d.importe(), d.moneda(), d.cuentaOrigen(), d.estado(), d.fecha());
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaCuentas aRespuestaCuentas(Resultado<List<DatosMashup.Cuenta>> resultado) {
        ContratoMashup.RespuestaCuentas respuesta = envolver(new ContratoMashup.RespuestaCuentas(), resultado);
        if (resultado.datos() != null) {
            for (DatosMashup.Cuenta d : resultado.datos()) {
                respuesta.getCuentas().add(new ContratoMashup.Cuenta(d.id(), d.numero(), d.tipo(), d.saldo(), d.moneda(), d.estado()));
            }
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaMovimientos aRespuestaMovimientos(Resultado<List<DatosMashup.Movimiento>> resultado) {
        ContratoMashup.RespuestaMovimientos respuesta = envolver(new ContratoMashup.RespuestaMovimientos(), resultado);
        if (resultado.datos() != null) {
            for (DatosMashup.Movimiento d : resultado.datos()) {
                respuesta.getMovimientos().add(new ContratoMashup.Movimiento(d.fecha(), d.tipo(), d.valor(), d.descripcion(), d.saldoResultante()));
            }
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaAgencias aRespuestaAgencias(Resultado<List<DatosMashup.Agencia>> resultado) {
        ContratoMashup.RespuestaAgencias respuesta = envolver(new ContratoMashup.RespuestaAgencias(), resultado);
        if (resultado.datos() != null) {
            for (DatosMashup.Agencia d : resultado.datos()) {
                respuesta.getAgencias().add(new ContratoMashup.Agencia(d.id(), d.codigo(), d.nombre(), d.direccion(), d.ciudad(), d.provincia(), d.telefono(), d.horario(), d.servicios(), d.latitud(), d.longitud()));
            }
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaComercios aRespuestaComercios(Resultado<List<DatosMashup.Comercio>> resultado) {
        ContratoMashup.RespuestaComercios respuesta = envolver(new ContratoMashup.RespuestaComercios(), resultado);
        if (resultado.datos() != null) {
            for (DatosMashup.Comercio d : resultado.datos()) {
                respuesta.getComercios().add(new ContratoMashup.Comercio(d.id(), d.nombre(), d.ruc(), d.numeroCuenta(), d.estado(), d.idQR(), d.token()));
            }
        }
        return respuesta;
    }

    public static ContratoMashup.RespuestaPagos aRespuestaPagos(Resultado<List<DatosMashup.Pago>> resultado) {
        ContratoMashup.RespuestaPagos respuesta = envolver(new ContratoMashup.RespuestaPagos(), resultado);
        if (resultado.datos() != null) {
            for (DatosMashup.Pago d : resultado.datos()) {
                respuesta.getPagos().add(new ContratoMashup.Pago(d.referencia(), d.cliente(), d.comercio(), d.importe(), d.moneda(), d.cuentaOrigen(), d.estado(), d.fecha()));
            }
        }
        return respuesta;
    }
}
