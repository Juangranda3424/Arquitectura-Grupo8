package ec.edu.monster.mashup.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import ec.edu.monster.api.RespuestaHttp;
import ec.edu.monster.api.Transporte;
import ec.edu.monster.api.TransporteHttp;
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
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;

/**
 * Cliente REST de los servicios del Mashup del servidor ({@code mashup/...} bajo la URL base de la API). Arma las
 * peticiones, lee la envoltura {@code estado/codigo/mensaje} (también cuando el HTTP es de error: el mensaje del servidor
 * nunca se descarta) y convierte los datos, que viajan como texto, en los objetos que muestran las vistas. No abre
 * conexiones: eso es del {@link Transporte}.
 */
public final class ClienteMashupApi implements ClienteMashup {

    private static final String ESTADO_OK = "OK";

    private final Transporte transporte;

    public ClienteMashupApi(Transporte transporte) {
        this.transporte = transporte;
    }

    /** Cliente hacia la URL de {@code ConfiguracionApi}. */
    public static ClienteMashup crear() {
        return new ClienteMashupApi(TransporteHttp.crear());
    }

    // ---------------------------------------------------------------- acceso

    @Override
    public UsuarioSesion login(String usuario, String clave) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("usuario", usuario == null ? "" : usuario);
        cuerpo.addProperty("clave", clave == null ? "" : clave);
        return dato(llamar("POST", "mashup/auth/login", cuerpo.toString(), null),
                d -> new UsuarioSesion(Long.valueOf(texto(d, "clienteId")), texto(d, "nombre"), texto(d, "rol")));
    }

    @Override
    public PerfilCliente perfil(AccesoMashup acceso) {
        return dato(llamar("GET", "mashup/auth/perfil", null, acceso),
                d -> new PerfilCliente(texto(d, "nombreCompleto"), texto(d, "identificacion"), texto(d, "correo"),
                        texto(d, "telefono")));
    }

    // ---------------------------------------------------------------- banca

    @Override
    public List<CuentaResumen> cuentas(AccesoMashup acceso) {
        return lista(llamar("GET", "mashup/cuentas", null, acceso), ClienteMashupApi::cuenta);
    }

    @Override
    public List<MovimientoDetalle> movimientos(AccesoMashup acceso, String idCuenta) {
        return lista(llamar("GET", "mashup/cuentas/" + codificar(idCuenta) + "/movimientos", null, acceso),
                d -> new MovimientoDetalle(fecha(texto(d, "fecha")), TipoMovimiento.valueOf(texto(d, "tipo")),
                        decimal(d, "valor"), texto(d, "descripcion"), decimal(d, "saldoResultante")));
    }

    @Override
    public ResultadoOperacion depositar(AccesoMashup acceso, String idCuenta, String valor) {
        return operacion("mashup/cuentas/" + codificar(idCuenta) + "/depositos", acceso, valor);
    }

    @Override
    public ResultadoOperacion retirar(AccesoMashup acceso, String idCuenta, String valor) {
        return operacion("mashup/cuentas/" + codificar(idCuenta) + "/retiros", acceso, valor);
    }

    private ResultadoOperacion operacion(String ruta, AccesoMashup acceso, String valor) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("valor", valor == null ? "" : valor);
        return dato(llamar("POST", ruta, cuerpo.toString(), acceso),
                d -> new ResultadoOperacion(TipoMovimiento.valueOf(texto(d, "tipo")), decimal(d, "valor"),
                        decimal(d, "saldoAnterior"), decimal(d, "saldoNuevo"), texto(d, "numeroCuenta"),
                        texto(d, "moneda")));
    }

    // ---------------------------------------------------------------- consultas con servicios externos

    @Override
    public Conversion convertirCuenta(AccesoMashup acceso, String idCuenta, String destino) {
        return conversion("mashup/consultas/conversion?cuenta=" + codificar(idCuenta) + "&destino="
                + codificar(destino), acceso);
    }

    @Override
    public Conversion convertirImporte(AccesoMashup acceso, String importe, String origen, String destino) {
        return conversion("mashup/consultas/conversion?importe=" + codificar(importe) + "&origen="
                + codificar(origen) + "&destino=" + codificar(destino), acceso);
    }

    private Conversion conversion(String ruta, AccesoMashup acceso) {
        return dato(llamar("GET", ruta, null, acceso), d -> {
            String fecha = texto(d, "fecha");
            return new Conversion(decimal(d, "importe"), texto(d, "origen"), texto(d, "destino"),
                    decimal(d, "tasa"), fecha == null ? null : LocalDate.parse(fecha), decimal(d, "resultado"));
        });
    }

    @Override
    public List<AgenciaMapa> agencias(AccesoMashup acceso) {
        return lista(llamar("GET", "mashup/consultas/agencias", null, acceso),
                d -> new AgenciaMapa(Long.valueOf(texto(d, "id")), texto(d, "codigo"), texto(d, "nombre"),
                        texto(d, "direccion"), texto(d, "ciudad"), texto(d, "provincia"), texto(d, "telefono"),
                        texto(d, "horario"), texto(d, "servicios"), decimal(d, "latitud"), decimal(d, "longitud")));
    }

    // ---------------------------------------------------------------- comercios y QR

    @Override
    public List<ComercioResumen> comercios(AccesoMashup acceso) {
        return lista(llamar("GET", "mashup/comercios", null, acceso), ClienteMashupApi::comercio);
    }

    @Override
    public List<ComercioResumen> registrarComercio(AccesoMashup acceso, SolicitudComercio s) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("nombre", s.nombre());
        cuerpo.addProperty("ruc", s.ruc());
        cuerpo.addProperty("direccion", s.direccion());
        cuerpo.addProperty("telefono", s.telefono());
        cuerpo.addProperty("correo", s.correo());
        return lista(llamar("POST", "mashup/comercios", cuerpo.toString(), acceso), ClienteMashupApi::comercio);
    }

    @Override
    public ImagenQr generarQr(AccesoMashup acceso, String idComercio) {
        return imagen(llamar("POST", "mashup/comercios/" + codificar(idComercio) + "/qr", "{}", acceso));
    }

    @Override
    public ImagenQr qr(AccesoMashup acceso, String idQr) {
        return imagen(llamar("GET", "mashup/comercios/qr/" + codificar(idQr), null, acceso));
    }

    private static ImagenQr imagen(JsonObject respuesta) {
        return dato(respuesta, d -> new ImagenQr(Long.valueOf(texto(d, "idQR")), texto(d, "contenido"),
                Base64.getDecoder().decode(texto(d, "imagenBase64"))));
    }

    // ---------------------------------------------------------------- pagos QR

    @Override
    public DatosComercio identificarComercio(AccesoMashup acceso, String token) {
        return dato(llamar("GET", "mashup/pagos/comercio?token=" + codificar(token), null, acceso),
                d -> new DatosComercio(texto(d, "nombre"), texto(d, "ruc"), texto(d, "direccion")));
    }

    @Override
    public String pagar(AccesoMashup acceso, String idCuenta, String token, String importe, String clave) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("idCuenta", idCuenta == null ? "" : idCuenta);
        cuerpo.addProperty("token", token == null ? "" : token);
        cuerpo.addProperty("importe", importe == null ? "" : importe);
        cuerpo.addProperty("clave", clave == null ? "" : clave);
        return dato(llamar("POST", "mashup/pagos", cuerpo.toString(), acceso), d -> texto(d, "referencia"));
    }

    @Override
    public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
        return dato(llamar("GET", "mashup/pagos/" + codificar(referencia), null, acceso),
                ClienteMashupApi::pago);
    }

    @Override
    public List<PagoDetalle> historialPagos(AccesoMashup acceso) {
        return lista(llamar("GET", "mashup/pagos/historial", null, acceso), ClienteMashupApi::pago);
    }

    // ---------------------------------------------------------------- conversión de datos

    private static CuentaResumen cuenta(JsonObject d) {
        return new CuentaResumen(Long.valueOf(texto(d, "id")), texto(d, "numero"), texto(d, "tipo"),
                decimal(d, "saldo"), texto(d, "moneda"), texto(d, "estado"));
    }

    private static ComercioResumen comercio(JsonObject d) {
        String idQr = texto(d, "idQR");
        return new ComercioResumen(Long.valueOf(texto(d, "id")), texto(d, "nombre"), texto(d, "ruc"),
                texto(d, "numeroCuenta"), texto(d, "estado"), idQr == null ? null : Long.valueOf(idQr),
                texto(d, "token"));
    }

    private static PagoDetalle pago(JsonObject d) {
        String fecha = texto(d, "fecha");
        return new PagoDetalle(texto(d, "referencia"), texto(d, "cliente"), texto(d, "comercio"),
                decimal(d, "importe"), texto(d, "moneda"), texto(d, "cuentaOrigen"), texto(d, "estado"),
                fecha == null ? null : fecha(fecha));
    }

    private static LocalDateTime fecha(String texto) {
        return LocalDateTime.parse(texto);
    }

    private static String texto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || valor.isJsonNull() ? null : valor.getAsString();
    }

    private static BigDecimal decimal(JsonObject objeto, String campo) {
        String valor = texto(objeto, campo);
        return valor == null ? null : new BigDecimal(valor);
    }

    /** Convierte el objeto {@code datos}; si falta o un valor no se puede leer, la respuesta no se entiende. */
    private static <T> T dato(JsonObject respuesta, Function<JsonObject, T> conversor) {
        JsonElement datos = respuesta.get("datos");
        if (datos == null || !datos.isJsonObject()) {
            throw ilegible(null);
        }
        try {
            return conversor.apply(datos.getAsJsonObject());
        } catch (RuntimeException e) {
            throw ilegible(e);
        }
    }

    /** Convierte cada elemento de {@code datos}; si un valor no se puede leer, la respuesta no se entiende. */
    private static <T> List<T> lista(JsonObject respuesta, Function<JsonObject, T> conversor) {
        JsonElement datos = respuesta.get("datos");
        if (datos == null || !datos.isJsonArray()) {
            throw ilegible(null);
        }
        JsonArray elementos = datos.getAsJsonArray();
        List<T> resultado = new ArrayList<>(elementos.size());
        try {
            for (JsonElement elemento : elementos) {
                resultado.add(conversor.apply(elemento.getAsJsonObject()));
            }
        } catch (RuntimeException e) {
            throw ilegible(e);
        }
        return resultado;
    }

    private static ExcepcionMashup ilegible(Throwable causa) {
        return new ExcepcionMashup(ExcepcionMashup.SRV_000, ExcepcionServicio.MENSAJE_SRV_000, causa);
    }

    // ---------------------------------------------------------------- transporte

    private JsonObject llamar(String metodo, String ruta, String cuerpo, AccesoMashup acceso) {
        RespuestaHttp respuesta;
        try {
            respuesta = transporte.enviar(metodo, ruta, cuerpo, acceso == null ? null : acceso.cabecera());
        } catch (IOException e) {
            throw new ExcepcionMashup(ExcepcionMashup.RED, ExcepcionServicio.MENSAJE_RED, e);
        }
        JsonObject envoltura = leer(respuesta);
        if (!ESTADO_OK.equals(texto(envoltura, "estado"))) {
            String mensaje = texto(envoltura, "mensaje");
            throw new ExcepcionMashup(texto(envoltura, "codigo"),
                    mensaje == null || mensaje.isBlank() ? ExcepcionServicio.MENSAJE_SRV_000 : mensaje);
        }
        // Un OK que no es un OK de verdad (p. ej. una página de un proxy con HTTP 200) no tiene datos
        return envoltura;
    }

    private static JsonObject leer(RespuestaHttp respuesta) {
        String cuerpo = respuesta.cuerpo();
        try {
            JsonElement json = cuerpo == null || cuerpo.isBlank() ? null : JsonParser.parseString(cuerpo);
            if (json != null && json.isJsonObject() && json.getAsJsonObject().has("estado")) {
                return json.getAsJsonObject();
            }
        } catch (JsonParseException e) {
            // se informa abajo
        }
        throw new ExcepcionMashup(ExcepcionMashup.SRV_000,
                ExcepcionServicio.MENSAJE_SRV_000 + " (HTTP " + respuesta.codigo() + ")");
    }

    /** Codifica un valor de ruta o de consulta (los espacios salen como %20). */
    private static String codificar(String valor) {
        return URLEncoder.encode(valor == null ? "" : valor, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
