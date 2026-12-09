package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClientesFalsos.error;
import static ec.edu.monster.pruebas.ClientesFalsos.movimiento;
import static ec.edu.monster.pruebas.Verificador.falso;
import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.lanza;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.dto.RespuestaBaseDto;
import ec.edu.monster.dto.RespuestaLoginDto;
import ec.edu.monster.dto.RespuestaMovimientosDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.pruebas.ClientesFalsos.AutenticacionFalsa;
import ec.edu.monster.pruebas.ClientesFalsos.ReporteFalso;
import ec.edu.monster.pruebas.ClientesFalsos.TransaccionFalsa;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.servicios.ServicioBase;
import java.util.Collections;
import java.util.List;

/**
 * Pruebas manuales de la capa de servicios (ejecutar con <i>Run File</i>). Cada una replica un método JUnit del
 * mismo nombre; el Javadoc indica de cuál.
 */
public class PruebasServicio {

    /** Expone la verificación protegida de la base para poder probarla. */
    private static class ServicioDePrueba extends ServicioBase {
        <R extends RespuestaBaseDto> R comprobar(R respuesta) {
            return verificar(respuesta);
        }
    }

    private static Sesion sesionIniciada() {
        Sesion sesion = new Sesion();
        sesion.iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        return sesion;
    }

    private static RespuestaBaseDto respuesta(String estado, String codigo, String mensaje) {
        RespuestaBaseDto r = new RespuestaBaseDto();
        r.setEstado(estado);
        r.setCodigo(codigo);
        r.setMensaje(mensaje);
        return r;
    }

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de servicio", primera);
        PruebasServicio p = new PruebasServicio();

        v.ejecutar("unaRespuestaDeErrorLanzaExcepcionConElCodigoYElMensajeDelServidor",
                p::unaRespuestaDeErrorLanzaExcepcionConElCodigoYElMensajeDelServidor);
        v.ejecutar("unaRespuestaNulaSeTrataComoRespuestaIlegible", p::unaRespuestaNulaSeTrataComoRespuestaIlegible);
        v.ejecutar("unLoginCorrectoIniciaLaSesionConUsuarioClaveYDatosDelEmpleado",
                p::unLoginCorrectoIniciaLaSesionConUsuarioClaveYDatosDelEmpleado);
        v.ejecutar("credencialesInvalidasLanzanElCodigoYElMensajeDelServidorYNoIniciaSesion",
                p::credencialesInvalidasLanzanElCodigoYElMensajeDelServidorYNoIniciaSesion);
        v.ejecutar("depositarEnviaLaCuentaElImporteYLasCredencialesDeLaSesion",
                p::depositarEnviaLaCuentaElImporteYLasCredencialesDeLaSesion);
        v.ejecutar("elImporteConComaSeEnviaConPuntoDecimal", p::elImporteConComaSeEnviaConPuntoDecimal);
        v.ejecutar("retirarEnviaSoloLaCuentaElImporteYLasCredencialesSinClaveDeCuenta",
                p::retirarEnviaSoloLaCuentaElImporteYLasCredencialesSinClaveDeCuenta);
        v.ejecutar("transferirEnviaLasDosCuentasEnOrdenElImporteYLasCredenciales",
                p::transferirEnviaLasDosCuentasEnOrdenElImporteYLasCredenciales);
        v.ejecutar("sinSesionNoSeLlamaAlServidorEnNingunaOperacion",
                p::sinSesionNoSeLlamaAlServidorEnNingunaOperacion);
        v.ejecutar("losMovimientosLlegaranEnElOrdenDelServidorSinReordenarlos",
                p::losMovimientosLlegaranEnElOrdenDelServidorSinReordenarlos);
        return v;
    }

    /** Réplica de ServicioBaseTest.unaRespuestaDeErrorLanzaExcepcionConElCodigoYElMensajeDelServidor */
    private void unaRespuestaDeErrorLanzaExcepcionConElCodigoYElMensajeDelServidor() {
        ServicioDePrueba servicio = new ServicioDePrueba();

        ExcepcionServicio e = lanza("CTA-004",
                () -> servicio.comprobar(respuesta("ERROR", "CTA-004", "Saldo insuficiente")));

        igual("Saldo insuficiente", e.getMessage());
        falso(e.servidorNoDisponible(), "un error de negocio no es servidor no disponible");
    }

    /** Réplica de ServicioBaseTest.unaRespuestaNulaSeTrataComoRespuestaIlegible */
    private void unaRespuestaNulaSeTrataComoRespuestaIlegible() {
        ServicioDePrueba servicio = new ServicioDePrueba();

        ExcepcionServicio e = lanza(ExcepcionServicio.SRV_000, () -> servicio.comprobar(null));

        igual(ExcepcionServicio.MENSAJE_SRV_000, e.getMessage());
        verdadero(e.respuestaIlegible(), "la respuesta nula es ilegible");
    }

    /** Réplica de AutenticacionServicioTest.unLoginCorrectoIniciaLaSesionConUsuarioClaveYDatosDelEmpleado */
    private void unLoginCorrectoIniciaLaSesionConUsuarioClaveYDatosDelEmpleado() {
        AutenticacionFalsa cliente = new AutenticacionFalsa();
        Sesion sesion = new Sesion();
        AutenticacionServicio servicio = new AutenticacionServicio(cliente, sesion);

        RespuestaLoginDto respuesta = servicio.iniciarSesion("cromero", "chicho");

        verdadero(respuesta == cliente.respuesta, "devuelve la respuesta del servidor");
        verdadero(sesion.estaActiva(), "la sesión queda activa");
        igual("cromero", sesion.getUsuario());
        igual("chicho", sesion.getClave());
        igual("0001", sesion.getCodigoEmpleado());
        igual("Carlos Alberto", sesion.getNombre());
        igual("Romero", sesion.getPaterno());
        igual("Castillo", sesion.getMaterno());
    }

    /** Réplica de AutenticacionServicioTest.credencialesInvalidasLanzanElCodigoYElMensajeDelServidorYNoIniciaSesion */
    private void credencialesInvalidasLanzanElCodigoYElMensajeDelServidorYNoIniciaSesion() {
        AutenticacionFalsa cliente = new AutenticacionFalsa();
        Sesion sesion = new Sesion();
        AutenticacionServicio servicio = new AutenticacionServicio(cliente, sesion);
        cliente.respuesta = error(new RespuestaLoginDto(), "AUTH-001", "Usuario o clave incorrectos");

        ExcepcionServicio e = lanza("AUTH-001", () -> servicio.iniciarSesion("cromero", "mal"));

        igual("Usuario o clave incorrectos", e.getMessage());
        falso(sesion.estaActiva(), "la sesión no se inicia");
        igual(null, sesion.getClave());
    }

    /** Réplica de CuentaServicioTest.depositarEnviaLaCuentaElImporteYLasCredencialesDeLaSesion */
    private void depositarEnviaLaCuentaElImporteYLasCredencialesDeLaSesion() {
        TransaccionFalsa cliente = new TransaccionFalsa();
        CuentaServicio servicio = new CuentaServicio(cliente, sesionIniciada());

        verdadero(servicio.depositar("00100001", "100.50") == cliente.deposito, "devuelve la respuesta del servidor");

        igual(Collections.singletonList("realizarDeposito(00100001,100.50,cromero,chicho)"), cliente.llamadas);
    }

    /** Réplica de CuentaServicioTest.elImporteConComaSeEnviaConPuntoDecimal */
    private void elImporteConComaSeEnviaConPuntoDecimal() {
        TransaccionFalsa cliente = new TransaccionFalsa();
        CuentaServicio servicio = new CuentaServicio(cliente, sesionIniciada());

        servicio.depositar("00100001", "100,50");

        igual(Collections.singletonList("realizarDeposito(00100001,100.50,cromero,chicho)"), cliente.llamadas);
    }

    /** Réplica de CuentaServicioTest.retirarEnviaSoloLaCuentaElImporteYLasCredencialesSinClaveDeCuenta */
    private void retirarEnviaSoloLaCuentaElImporteYLasCredencialesSinClaveDeCuenta() {
        TransaccionFalsa cliente = new TransaccionFalsa();
        CuentaServicio servicio = new CuentaServicio(cliente, sesionIniciada());

        RespuestaRetiroDto respuesta = servicio.retirar("00100001", "50");

        verdadero(respuesta == cliente.retiro, "devuelve la respuesta del servidor");
        igual(Collections.singletonList("realizarRetiro(00100001,50,cromero,chicho)"), cliente.llamadas);
    }

    /** Réplica de CuentaServicioTest.transferirEnviaLasDosCuentasEnOrdenElImporteYLasCredenciales */
    private void transferirEnviaLasDosCuentasEnOrdenElImporteYLasCredenciales() {
        TransaccionFalsa cliente = new TransaccionFalsa();
        CuentaServicio servicio = new CuentaServicio(cliente, sesionIniciada());

        RespuestaTransferenciaDto respuesta = servicio.transferir("00200001", "00200002", "200");

        verdadero(respuesta == cliente.transferencia, "devuelve la respuesta del servidor");
        igual(Collections.singletonList("realizarTransferencia(00200001,00200002,200,cromero,chicho)"), cliente.llamadas);
    }

    /** Réplica de CuentaServicioTest.sinSesionNoSeLlamaAlServidorEnNingunaOperacion */
    private void sinSesionNoSeLlamaAlServidorEnNingunaOperacion() {
        TransaccionFalsa cliente = new TransaccionFalsa();
        Sesion sesion = sesionIniciada();
        CuentaServicio servicio = new CuentaServicio(cliente, sesion);
        sesion.limpiar();

        lanza(IllegalStateException.class, () -> servicio.depositar("00100001", "1"));
        lanza(IllegalStateException.class, () -> servicio.retirar("00100001", "1"));
        lanza(IllegalStateException.class, () -> servicio.transferir("00200001", "00200002", "1"));
        verdadero(cliente.llamadas.isEmpty(), "no se llamó al servidor");
    }

    /** Réplica de MovimientoServicioTest.losMovimientosLlegaranEnElOrdenDelServidorSinReordenarlos */
    private void losMovimientosLlegaranEnElOrdenDelServidorSinReordenarlos() {
        ReporteFalso cliente = new ReporteFalso();
        MovimientoServicio servicio = new MovimientoServicio(cliente, sesionIniciada());
        cliente.respuesta.getMovimientos().add(
                movimiento("16", "2026-10-26", "Transferencia salida", "SALIDA", "200.00", "00200002"));
        cliente.respuesta.getMovimientos().add(
                movimiento("15", "2022-03-15", "Deposito", "INGRESO", "1000.00", null));

        RespuestaMovimientosDto respuesta = servicio.consultar("00200001");

        igual(2, respuesta.getMovimientos().size());
        igual("16", respuesta.getMovimientos().get(0).getNumeroMovimiento());
        igual("00200002", respuesta.getMovimientos().get(0).getCuentaReferencia());
        igual("15", respuesta.getMovimientos().get(1).getNumeroMovimiento());
        igual(null, respuesta.getMovimientos().get(1).getCuentaReferencia());
    }
}
