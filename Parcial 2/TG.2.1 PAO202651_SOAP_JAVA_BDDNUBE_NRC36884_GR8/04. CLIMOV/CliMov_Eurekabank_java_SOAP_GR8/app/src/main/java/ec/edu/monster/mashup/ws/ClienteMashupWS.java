package ec.edu.monster.mashup.ws;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.DatosComercio;
import ec.edu.monster.mashup.modelo.FechaTexto;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.PerfilCliente;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.SolicitudComercio;
import ec.edu.monster.mashup.modelo.TipoMovimiento;
import ec.edu.monster.mashup.modelo.UsuarioMashup;
import ec.edu.monster.ws.ClienteSoapHttp;
import ec.edu.monster.ws.SoapXml;

import org.w3c.dom.Element;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Cliente SOAP de los servicios del Mashup ({@code ServicioMashup}) para Android: arma el sobre con
 * {@link ClienteSoapHttp} (sin JAX-WS ni proxy generado), lee el elemento {@code respuesta} por nombre local y convierte
 * los datos, que viajan como texto, en los objetos que muestran las pantallas. El servidor no guarda sesión: cada
 * operación lleva el usuario y la clave de {@link AccesoMashup}. Todas las operaciones lanzan {@link ExcepcionServicio}
 * con el código y el mensaje del servidor si responde con un error, {@code RED} si no responde y {@code SRV-000} si la
 * respuesta no se entiende. Debe invocarse fuera del hilo principal.
 */
public final class ClienteMashupWS implements ClienteMashup {

    private static final String SERVICIO = "ServicioMashup";
    private static final String ESTADO_OK = "OK";

    /** Convierte el elemento {@code respuesta} (o uno de sus elementos de lista) en un valor del modelo. */
    private interface Conversor<T> {
        T convertir(Element datos);
    }

    private final ClienteSoapHttp soap;

    /** @param urlServicio URL completa del servicio, de {@code res/values/config.xml} (R9) */
    public ClienteMashupWS(String urlServicio) {
        this(new ClienteSoapHttp(urlServicio, SERVICIO));
    }

    /** Para pruebas: un transporte sustituible. */
    public ClienteMashupWS(ClienteSoapHttp soap) {
        this.soap = soap;
    }

    // ---------------------------------------------------------------- acceso

    @Override
    public UsuarioMashup login(String usuario, String clave) {
        Element r = enviar("mashupIniciarSesion", SoapXml.parametros("usuario", vacio(usuario), "clave", vacio(clave)));
        return dato(r, d -> new UsuarioMashup(Long.valueOf(requerido(d, "clienteId")), texto(d, "nombre"),
                texto(d, "rol")));
    }

    @Override
    public PerfilCliente perfil(AccesoMashup acceso) {
        Element r = enviar("mashupObtenerPerfil", credenciales(acceso));
        return dato(r, d -> new PerfilCliente(texto(d, "nombreCompleto"), texto(d, "identificacion"),
                texto(d, "correo"), texto(d, "telefono")));
    }

    // ---------------------------------------------------------------- banca

    @Override
    public List<CuentaResumen> cuentas(AccesoMashup acceso) {
        return lista(enviar("mashupListarCuentas", credenciales(acceso)), "cuentas", "cuenta",
                ClienteMashupWS::cuenta);
    }

    @Override
    public List<MovimientoDetalle> movimientos(AccesoMashup acceso, String idCuenta) {
        return lista(enviar("mashupListarMovimientos", credenciales(acceso, "idCuenta", vacio(idCuenta))),
                "movimientos", "movimiento",
                d -> new MovimientoDetalle(fechaHora(d, "fecha"), TipoMovimiento.valueOf(requerido(d, "tipo")),
                        decimal(d, "valor"), texto(d, "descripcion"), decimal(d, "saldoResultante")));
    }

    @Override
    public ResultadoOperacion depositar(AccesoMashup acceso, String idCuenta, String valor) {
        return operacion(enviar("mashupDepositar", credenciales(acceso, "idCuenta", vacio(idCuenta),
                "valor", vacio(valor))));
    }

    @Override
    public ResultadoOperacion retirar(AccesoMashup acceso, String idCuenta, String valor) {
        return operacion(enviar("mashupRetirar", credenciales(acceso, "idCuenta", vacio(idCuenta),
                "valor", vacio(valor))));
    }

    private static ResultadoOperacion operacion(Element r) {
        return dato(r, d -> new ResultadoOperacion(TipoMovimiento.valueOf(requerido(d, "tipo")), decimal(d, "valor"),
                decimal(d, "saldoAnterior"), decimal(d, "saldoNuevo"), texto(d, "numeroCuenta"),
                texto(d, "moneda")));
    }

    // ---------------------------------------------------------------- consultas con servicios externos

    @Override
    public Conversion convertirCuenta(AccesoMashup acceso, String idCuenta, String destino) {
        return conversion(enviar("mashupConvertirMoneda", credenciales(acceso, "cuenta", vacio(idCuenta),
                "importe", "", "origen", "", "destino", vacio(destino))));
    }

    @Override
    public Conversion convertirImporte(AccesoMashup acceso, String importe, String origen, String destino) {
        return conversion(enviar("mashupConvertirMoneda", credenciales(acceso, "cuenta", "",
                "importe", vacio(importe), "origen", vacio(origen), "destino", vacio(destino))));
    }

    private static Conversion conversion(Element r) {
        return dato(r, d -> new Conversion(decimal(d, "importe"), texto(d, "origen"), texto(d, "destino"),
                decimal(d, "tasa"), fecha(d, "fecha"), decimal(d, "resultado")));
    }

    @Override
    public List<AgenciaMapa> agencias(AccesoMashup acceso) {
        return lista(enviar("mashupListarAgencias", credenciales(acceso)), "agencias", "agencia",
                d -> new AgenciaMapa(Long.valueOf(requerido(d, "id")), texto(d, "codigoAgencia"), texto(d, "nombre"),
                        texto(d, "direccion"), texto(d, "ciudad"), texto(d, "provincia"), texto(d, "telefono"),
                        texto(d, "horario"), texto(d, "servicios"), decimal(d, "latitud"), decimal(d, "longitud")));
    }

    // ---------------------------------------------------------------- comercios y QR

    @Override
    public List<ComercioResumen> comercios(AccesoMashup acceso) {
        return lista(enviar("mashupListarComercios", credenciales(acceso)), "comercios", "comercio",
                ClienteMashupWS::comercio);
    }

    @Override
    public List<ComercioResumen> registrarComercio(AccesoMashup acceso, SolicitudComercio s) {
        return lista(enviar("mashupRegistrarComercio", credenciales(acceso,
                "nombre", vacio(s.getNombre()), "ruc", vacio(s.getRuc()), "direccion", vacio(s.getDireccion()),
                "telefono", vacio(s.getTelefono()), "correo", vacio(s.getCorreo()))),
                "comercios", "comercio", ClienteMashupWS::comercio);
    }

    @Override
    public ImagenQr generarQr(AccesoMashup acceso, String idComercio) {
        return imagen(enviar("mashupGenerarQr", credenciales(acceso, "idComercio", vacio(idComercio))));
    }

    @Override
    public ImagenQr qr(AccesoMashup acceso, String idQr) {
        return imagen(enviar("mashupObtenerQr", credenciales(acceso, "idQr", vacio(idQr))));
    }

    private static ImagenQr imagen(Element r) {
        return dato(r, d -> new ImagenQr(Long.valueOf(requerido(d, "idQR")), texto(d, "contenido"),
                requerido(d, "imagenBase64")));
    }

    // ---------------------------------------------------------------- pagos QR

    @Override
    public DatosComercio identificarComercio(AccesoMashup acceso, String token) {
        Element r = enviar("mashupIdentificarComercio", credenciales(acceso, "token", vacio(token)));
        return dato(r, d -> new DatosComercio(texto(d, "nombre"), texto(d, "ruc"), texto(d, "direccion")));
    }

    @Override
    public String pagar(AccesoMashup acceso, String idCuenta, String token, String importe, String clave) {
        Element r = enviar("mashupPagarConQr", credenciales(acceso, "idCuenta", vacio(idCuenta),
                "token", vacio(token), "importe", vacio(importe), "claveIdempotencia", vacio(clave)));
        return dato(r, d -> requerido(d, "referencia"));
    }

    @Override
    public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
        Element r = enviar("mashupObtenerComprobante", credenciales(acceso, "referencia", vacio(referencia)));
        return dato(r, ClienteMashupWS::pago);
    }

    @Override
    public List<PagoDetalle> historialPagos(AccesoMashup acceso) {
        return lista(enviar("mashupListarHistorialPagos", credenciales(acceso)), "pagos", "pago",
                ClienteMashupWS::pago);
    }

    // ---------------------------------------------------------------- conversión de datos

    private static CuentaResumen cuenta(Element d) {
        return new CuentaResumen(Long.valueOf(requerido(d, "id")), texto(d, "numero"), texto(d, "tipo"),
                decimal(d, "saldo"), texto(d, "moneda"), texto(d, "estadoCuenta"));
    }

    private static ComercioResumen comercio(Element d) {
        String idQr = texto(d, "idQR");
        return new ComercioResumen(Long.valueOf(requerido(d, "id")), texto(d, "nombre"), texto(d, "ruc"),
                texto(d, "numeroCuenta"), texto(d, "estadoComercio"), idQr == null ? null : Long.valueOf(idQr),
                texto(d, "token"));
    }

    private static PagoDetalle pago(Element d) {
        return new PagoDetalle(texto(d, "referencia"), texto(d, "cliente"), texto(d, "comercio"),
                decimal(d, "importe"), texto(d, "moneda"), texto(d, "cuentaOrigen"), texto(d, "estadoPago"),
                fechaHora(d, "fecha"));
    }

    /** Valor de texto del campo, o {@code null} si falta. */
    private static String texto(Element elemento, String campo) {
        return SoapXml.texto(elemento, campo);
    }

    /** Valor de texto del campo; si falta, la respuesta no se entiende. */
    private static String requerido(Element elemento, String campo) {
        String valor = texto(elemento, campo);
        if (valor == null) {
            throw new IllegalArgumentException("Falta el campo " + campo);
        }
        return valor;
    }

    /** Fecha ISO del campo, validada: una fecha ilegible hace ilegible la respuesta y no falla al dibujarla. */
    private static String fecha(Element elemento, String campo) {
        String valor = texto(elemento, campo);
        if (valor != null) {
            FechaTexto.fecha(valor);
        }
        return valor;
    }

    /** Fecha y hora ISO del campo, validada (ver {@link #fecha}). */
    private static String fechaHora(Element elemento, String campo) {
        String valor = texto(elemento, campo);
        if (valor != null) {
            FechaTexto.fechaHoraSegundos(valor);
        }
        return valor;
    }

    private static BigDecimal decimal(Element elemento, String campo) {
        String valor = texto(elemento, campo);
        return valor == null ? null : new BigDecimal(valor);
    }

    private static String vacio(String valor) {
        return valor == null ? "" : valor;
    }

    /** Convierte la respuesta; si falta algo o un valor no se puede leer, la respuesta no se entiende. */
    private static <T> T dato(Element respuesta, Conversor<T> conversor) {
        try {
            return conversor.convertir(respuesta);
        } catch (RuntimeException e) {
            throw ilegible(e);
        }
    }

    /** Convierte cada elemento del contenedor; sin contenedor, la lista es vacía. */
    private static <T> List<T> lista(Element respuesta, String contenedor, String item, Conversor<T> conversor) {
        List<T> resultado = new ArrayList<>();
        try {
            for (Element elemento : SoapXml.elementos(respuesta, contenedor, item)) {
                resultado.add(conversor.convertir(elemento));
            }
        } catch (RuntimeException e) {
            throw ilegible(e);
        }
        return resultado;
    }

    private static ExcepcionServicio ilegible(Throwable causa) {
        return new ExcepcionServicio(ExcepcionServicio.SRV_000, ExcepcionServicio.MENSAJE_SRV_000, causa);
    }

    // ---------------------------------------------------------------- transporte

    /** Usuario y clave, seguidos de los parámetros propios de la operación (pares nombre/valor, en orden). */
    private static Map<String, String> credenciales(AccesoMashup acceso, String... propios) {
        Map<String, String> parametros = SoapXml.parametros("usuario", acceso.getUsuario(),
                "clave", acceso.getClave());
        for (int i = 0; i + 1 < propios.length; i += 2) {
            parametros.put(propios[i], propios[i + 1]);
        }
        return parametros;
    }

    /** Envía la operación y comprueba la envoltura: un {@code estado} distinto de OK es el error del servidor. */
    private Element enviar(String operacion, Map<String, String> parametros) {
        Element respuesta = soap.enviar(operacion, parametros);
        String estado = texto(respuesta, "estado");
        if (estado == null) {
            throw ilegible(null);
        }
        if (!ESTADO_OK.equals(estado)) {
            String mensaje = texto(respuesta, "mensaje");
            throw new ExcepcionServicio(texto(respuesta, "codigo"),
                    mensaje == null || mensaje.trim().isEmpty() ? ExcepcionServicio.MENSAJE_SRV_000 : mensaje);
        }
        return respuesta;
    }
}
