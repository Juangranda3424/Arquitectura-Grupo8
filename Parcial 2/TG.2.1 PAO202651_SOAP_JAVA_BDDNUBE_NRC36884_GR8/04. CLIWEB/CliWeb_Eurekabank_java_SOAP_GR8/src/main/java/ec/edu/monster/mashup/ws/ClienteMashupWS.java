package ec.edu.monster.mashup.ws;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.DatosComercio;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.PerfilCliente;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.SolicitudComercio;
import ec.edu.monster.mashup.modelo.TipoMovimiento;
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import ec.edu.monster.ws.ConfiguracionServicio;
import ec.edu.monster.ws.generado.mashup.MashupAgencia;
import ec.edu.monster.ws.generado.mashup.MashupComercio;
import ec.edu.monster.ws.generado.mashup.MashupCuenta;
import ec.edu.monster.ws.generado.mashup.MashupMovimiento;
import ec.edu.monster.ws.generado.mashup.MashupPago;
import ec.edu.monster.ws.generado.mashup.RespuestaBase;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupAgencias;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupComercios;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupConversion;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupCuentas;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupDatosComercio;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupMovimientos;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupOperacion;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupPago;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupPagos;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupPerfil;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupQr;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupReferencia;
import ec.edu.monster.ws.generado.mashup.RespuestaMashupSesion;
import ec.edu.monster.ws.generado.mashup.ServicioMashup;
import ec.edu.monster.ws.generado.mashup.ServicioMashup_Service;
import jakarta.xml.ws.WebServiceException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Cliente SOAP de los servicios del Mashup ({@code ServicioMashup}). Envuelve el proxy que genera {@code wsimport},
 * lee la envoltura {@code estado/codigo/mensaje} de cada respuesta y convierte los datos, que viajan como texto, en los
 * objetos que muestran las vistas. El servidor no guarda sesión: cada operación lleva el usuario y la clave de
 * {@link AccesoMashup}. Todas las operaciones lanzan {@link ExcepcionMashup} si el servidor responde con un error,
 * no responde o responde algo ilegible; nunca dejan salir una excepción de JAX-WS.
 */
public final class ClienteMashupWS implements ClienteMashup {

    private static final String ESTADO_OK = "OK";

    private final ServicioMashup puerto;

    public ClienteMashupWS(ServicioMashup puerto) {
        this.puerto = puerto;
    }

    /** Cliente listo para usar: puerto generado con la URL completa y los tiempos límite configurados. */
    public static ClienteMashup crear() {
        return new ClienteMashupWS(ConfiguracionServicio.configurar(
                new ServicioMashup_Service().getServicioMashupPort(), ConfiguracionServicio.urlMashup()));
    }

    // ---------------------------------------------------------------- acceso

    @Override
    public UsuarioSesion login(String usuario, String clave) {
        RespuestaMashupSesion r = llamar(() -> puerto.mashupIniciarSesion(vacio(usuario), vacio(clave)));
        return convertir(r, () -> new UsuarioSesion(Long.valueOf(r.getClienteId()), r.getNombre(), r.getRol()));
    }

    @Override
    public PerfilCliente perfil(AccesoMashup acceso) {
        RespuestaMashupPerfil r = llamar(() -> puerto.mashupObtenerPerfil(acceso.usuario(), acceso.clave()));
        return convertir(r, () -> new PerfilCliente(r.getNombreCompleto(), r.getIdentificacion(), r.getCorreo(),
                r.getTelefono()));
    }

    // ---------------------------------------------------------------- banca

    @Override
    public List<CuentaResumen> cuentas(AccesoMashup acceso) {
        RespuestaMashupCuentas r = llamar(() -> puerto.mashupListarCuentas(acceso.usuario(), acceso.clave()));
        return convertir(r, () -> lista(r.getCuentas() == null ? null : r.getCuentas().getCuenta(),
                ClienteMashupWS::cuenta));
    }

    @Override
    public List<MovimientoDetalle> movimientos(AccesoMashup acceso, String idCuenta) {
        RespuestaMashupMovimientos r = llamar(() -> puerto.mashupListarMovimientos(
                acceso.usuario(), acceso.clave(), idCuenta));
        return convertir(r, () -> lista(r.getMovimientos() == null ? null : r.getMovimientos().getMovimiento(),
                ClienteMashupWS::movimiento));
    }

    @Override
    public ResultadoOperacion depositar(AccesoMashup acceso, String idCuenta, String valor) {
        return operacion(llamar(() -> puerto.mashupDepositar(
                acceso.usuario(), acceso.clave(), idCuenta, vacio(valor))));
    }

    @Override
    public ResultadoOperacion retirar(AccesoMashup acceso, String idCuenta, String valor) {
        return operacion(llamar(() -> puerto.mashupRetirar(
                acceso.usuario(), acceso.clave(), idCuenta, vacio(valor))));
    }

    private static ResultadoOperacion operacion(RespuestaMashupOperacion r) {
        return convertir(r, () -> new ResultadoOperacion(TipoMovimiento.valueOf(r.getTipo()), decimal(r.getValor()),
                decimal(r.getSaldoAnterior()), decimal(r.getSaldoNuevo()), r.getNumeroCuenta(), r.getMoneda()));
    }

    // ---------------------------------------------------------------- consultas con servicios externos

    @Override
    public Conversion convertirCuenta(AccesoMashup acceso, String idCuenta, String destino) {
        return conversion(llamar(() -> puerto.mashupConvertirMoneda(
                acceso.usuario(), acceso.clave(), idCuenta, null, null, destino)));
    }

    @Override
    public Conversion convertirImporte(AccesoMashup acceso, String importe, String origen, String destino) {
        return conversion(llamar(() -> puerto.mashupConvertirMoneda(
                acceso.usuario(), acceso.clave(), null, importe, origen, destino)));
    }

    private static Conversion conversion(RespuestaMashupConversion r) {
        return convertir(r, () -> new Conversion(decimal(r.getImporte()), r.getOrigen(), r.getDestino(),
                decimal(r.getTasa()), r.getFecha() == null ? null : LocalDate.parse(r.getFecha()),
                decimal(r.getResultado())));
    }

    @Override
    public List<AgenciaMapa> agencias(AccesoMashup acceso) {
        RespuestaMashupAgencias r = llamar(() -> puerto.mashupListarAgencias(acceso.usuario(), acceso.clave()));
        return convertir(r, () -> lista(r.getAgencias() == null ? null : r.getAgencias().getAgencia(),
                ClienteMashupWS::agencia));
    }

    // ---------------------------------------------------------------- comercios y QR

    @Override
    public List<ComercioResumen> comercios(AccesoMashup acceso) {
        return comercios(llamar(() -> puerto.mashupListarComercios(acceso.usuario(), acceso.clave())));
    }

    @Override
    public List<ComercioResumen> registrarComercio(AccesoMashup acceso, SolicitudComercio s) {
        return comercios(llamar(() -> puerto.mashupRegistrarComercio(acceso.usuario(), acceso.clave(),
                s.nombre(), s.ruc(), s.direccion(), s.telefono(), s.correo())));
    }

    private static List<ComercioResumen> comercios(RespuestaMashupComercios r) {
        return convertir(r, () -> lista(r.getComercios() == null ? null : r.getComercios().getComercio(),
                ClienteMashupWS::comercio));
    }

    @Override
    public ImagenQr generarQr(AccesoMashup acceso, String idComercio) {
        return imagen(llamar(() -> puerto.mashupGenerarQr(acceso.usuario(), acceso.clave(), idComercio)));
    }

    @Override
    public ImagenQr qr(AccesoMashup acceso, String idQr) {
        return imagen(llamar(() -> puerto.mashupObtenerQr(acceso.usuario(), acceso.clave(), idQr)));
    }

    private static ImagenQr imagen(RespuestaMashupQr r) {
        return convertir(r, () -> new ImagenQr(Long.valueOf(r.getIdQR()), r.getContenido(),
                Base64.getDecoder().decode(r.getImagenBase64())));
    }

    // ---------------------------------------------------------------- pagos QR

    @Override
    public DatosComercio identificarComercio(AccesoMashup acceso, String token) {
        RespuestaMashupDatosComercio r = llamar(() -> puerto.mashupIdentificarComercio(
                acceso.usuario(), acceso.clave(), token));
        return convertir(r, () -> new DatosComercio(r.getNombre(), r.getRuc(), r.getDireccion()));
    }

    @Override
    public String pagar(AccesoMashup acceso, String idCuenta, String token, String importe, String clave) {
        RespuestaMashupReferencia r = llamar(() -> puerto.mashupPagarConQr(acceso.usuario(), acceso.clave(),
                vacio(idCuenta), vacio(token), vacio(importe), vacio(clave)));
        return convertir(r, () -> {
            if (r.getReferencia() == null) {
                throw new IllegalStateException("sin referencia");
            }
            return r.getReferencia();
        });
    }

    @Override
    public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
        RespuestaMashupPago r = llamar(() -> puerto.mashupObtenerComprobante(
                acceso.usuario(), acceso.clave(), referencia));
        return convertir(r, () -> pago(r.getReferencia(), r.getCliente(), r.getComercio(), r.getImporte(),
                r.getMoneda(), r.getCuentaOrigen(), r.getEstadoPago(), r.getFecha()));
    }

    @Override
    public List<PagoDetalle> historialPagos(AccesoMashup acceso) {
        RespuestaMashupPagos r = llamar(() -> puerto.mashupListarHistorialPagos(acceso.usuario(), acceso.clave()));
        return convertir(r, () -> lista(r.getPagos() == null ? null : r.getPagos().getPago(),
                p -> pago(p.getReferencia(), p.getCliente(), p.getComercio(), p.getImporte(), p.getMoneda(),
                        p.getCuentaOrigen(), p.getEstadoPago(), p.getFecha())));
    }

    // ---------------------------------------------------------------- conversión de datos

    private static CuentaResumen cuenta(MashupCuenta d) {
        return new CuentaResumen(Long.valueOf(d.getId()), d.getNumero(), d.getTipo(), decimal(d.getSaldo()),
                d.getMoneda(), d.getEstadoCuenta());
    }

    private static MovimientoDetalle movimiento(MashupMovimiento d) {
        return new MovimientoDetalle(LocalDateTime.parse(d.getFecha()), TipoMovimiento.valueOf(d.getTipo()),
                decimal(d.getValor()), d.getDescripcion(), decimal(d.getSaldoResultante()));
    }

    private static AgenciaMapa agencia(MashupAgencia d) {
        return new AgenciaMapa(Long.valueOf(d.getId()), d.getCodigoAgencia(), d.getNombre(), d.getDireccion(),
                d.getCiudad(), d.getProvincia(), d.getTelefono(), d.getHorario(), d.getServicios(),
                decimal(d.getLatitud()), decimal(d.getLongitud()));
    }

    private static ComercioResumen comercio(MashupComercio d) {
        return new ComercioResumen(Long.valueOf(d.getId()), d.getNombre(), d.getRuc(), d.getNumeroCuenta(),
                d.getEstadoComercio(), d.getIdQR() == null ? null : Long.valueOf(d.getIdQR()), d.getToken());
    }

    private static PagoDetalle pago(String referencia, String cliente, String comercio, String importe,
            String moneda, String cuentaOrigen, String estado, String fecha) {
        return new PagoDetalle(referencia, cliente, comercio, decimal(importe), moneda, cuentaOrigen, estado,
                fecha == null ? null : LocalDateTime.parse(fecha));
    }

    private static BigDecimal decimal(String valor) {
        return valor == null ? null : new BigDecimal(valor);
    }

    private static String vacio(String valor) {
        return valor == null ? "" : valor;
    }

    private static <S, T> List<T> lista(List<S> origen, Function<S, T> conversor) {
        List<T> resultado = new ArrayList<>();
        if (origen != null) {
            for (S elemento : origen) {
                resultado.add(conversor.apply(elemento));
            }
        }
        return resultado;
    }

    // ---------------------------------------------------------------- respuesta, errores y red

    /** Ejecuta la llamada del proxy y comprueba la envoltura; un fallo de red o de protocolo es {@code RED}. */
    private static <R extends RespuestaBase> R llamar(Supplier<R> llamada) {
        R respuesta;
        try {
            respuesta = llamada.get();
        } catch (WebServiceException e) {
            throw new ExcepcionMashup(ExcepcionMashup.RED, ExcepcionServicio.MENSAJE_RED, e);
        }
        if (respuesta == null || respuesta.getEstado() == null) {
            throw ilegible(null);
        }
        if (!ESTADO_OK.equals(respuesta.getEstado())) {
            String mensaje = respuesta.getMensaje();
            throw new ExcepcionMashup(respuesta.getCodigo(),
                    mensaje == null || mensaje.isBlank() ? ExcepcionServicio.MENSAJE_SRV_000 : mensaje);
        }
        return respuesta;
    }

    /** Convierte los datos; si falta algo o un valor no se puede leer, la respuesta no se entiende. */
    private static <T> T convertir(RespuestaBase respuesta, Supplier<T> conversor) {
        try {
            return conversor.get();
        } catch (RuntimeException e) {
            throw ilegible(e);
        }
    }

    private static ExcepcionMashup ilegible(Throwable causa) {
        return new ExcepcionMashup(ExcepcionMashup.SRV_000, ExcepcionServicio.MENSAJE_SRV_000, causa);
    }
}
