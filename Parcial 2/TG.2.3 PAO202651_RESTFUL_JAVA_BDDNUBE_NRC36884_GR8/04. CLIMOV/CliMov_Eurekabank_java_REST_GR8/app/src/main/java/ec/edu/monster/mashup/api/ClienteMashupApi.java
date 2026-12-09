package ec.edu.monster.mashup.api;

import static ec.edu.monster.api.AyudasApi.autorizacionBasic;
import static ec.edu.monster.api.AyudasApi.codificar;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import ec.edu.monster.api.RespuestaHttp;
import ec.edu.monster.api.Transporte;
import ec.edu.monster.api.TransporteHttp;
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

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente REST de los servicios del Mashup del servidor. Arma las peticiones, lee la envoltura
 * {@code estado/codigo/mensaje} (también cuando el HTTP es de error: el mensaje del servidor nunca se descarta) y
 * convierte los datos, que viajan como texto, en los objetos que muestran las pantallas. No abre conexiones: eso es del
 * {@link Transporte}. Lee el JSON como árbol (sin reflexión), así que no depende de R8.
 */
public final class ClienteMashupApi implements ClienteMashup {

    private static final String ESTADO_OK = "OK";

    /** Convierte un objeto JSON en un valor del modelo. */
    private interface Conversor<T> {
        T convertir(JsonObject datos);
    }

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
    public UsuarioMashup login(String usuario, String clave) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("usuario", usuario == null ? "" : usuario);
        cuerpo.addProperty("clave", clave == null ? "" : clave);
        return dato(llamar("POST", "mashup/auth/login", cuerpo.toString(), null),
                d -> new UsuarioMashup(Long.valueOf(texto(d, "clienteId")), texto(d, "nombre"), texto(d, "rol")));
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
                d -> new MovimientoDetalle(fechaHora(d, "fecha"), TipoMovimiento.valueOf(texto(d, "tipo")),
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
        return dato(llamar("GET", ruta, null, acceso),
                d -> new Conversion(decimal(d, "importe"), texto(d, "origen"), texto(d, "destino"),
                        decimal(d, "tasa"), fecha(d, "fecha"), decimal(d, "resultado")));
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
        cuerpo.addProperty("nombre", s.getNombre());
        cuerpo.addProperty("ruc", s.getRuc());
        cuerpo.addProperty("direccion", s.getDireccion());
        cuerpo.addProperty("telefono", s.getTelefono());
        cuerpo.addProperty("correo", s.getCorreo());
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
                requerido(d, "imagenBase64")));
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
        return dato(llamar("POST", "mashup/pagos", cuerpo.toString(), acceso), d -> requerido(d, "referencia"));
    }

    @Override
    public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
        return dato(llamar("GET", "mashup/pagos/" + codificar(referencia), null, acceso), ClienteMashupApi::pago);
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
        return new PagoDetalle(texto(d, "referencia"), texto(d, "cliente"), texto(d, "comercio"),
                decimal(d, "importe"), texto(d, "moneda"), texto(d, "cuentaOrigen"), texto(d, "estado"),
                fechaHora(d, "fecha"));
    }

    /** Valor de texto del campo, o {@code null} si falta. */
    private static String texto(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || valor.isJsonNull() ? null : valor.getAsString();
    }

    /** Valor de texto del campo; si falta, la respuesta no se entiende. */
    private static String requerido(JsonObject objeto, String campo) {
        String valor = texto(objeto, campo);
        if (valor == null) {
            throw new IllegalArgumentException("Falta el campo " + campo);
        }
        return valor;
    }

    /** Fecha ISO del campo, validada: una fecha ilegible hace ilegible la respuesta y no falla al dibujarla. */
    private static String fecha(JsonObject objeto, String campo) {
        String valor = texto(objeto, campo);
        if (valor != null) {
            FechaTexto.fecha(valor);
        }
        return valor;
    }

    /** Fecha y hora ISO del campo, validada (ver {@link #fecha}). */
    private static String fechaHora(JsonObject objeto, String campo) {
        String valor = texto(objeto, campo);
        if (valor != null) {
            FechaTexto.fechaHoraSegundos(valor);
        }
        return valor;
    }

    private static BigDecimal decimal(JsonObject objeto, String campo) {
        String valor = texto(objeto, campo);
        return valor == null ? null : new BigDecimal(valor);
    }

    /** Convierte el objeto {@code datos}; si falta o un valor no se puede leer, la respuesta no se entiende. */
    private static <T> T dato(JsonObject respuesta, Conversor<T> conversor) {
        JsonElement datos = respuesta.get("datos");
        if (datos == null || !datos.isJsonObject()) {
            throw ilegible(null);
        }
        try {
            return conversor.convertir(datos.getAsJsonObject());
        } catch (RuntimeException e) {
            throw ilegible(e);
        }
    }

    /** Convierte cada elemento de {@code datos}; si un valor no se puede leer, la respuesta no se entiende. */
    private static <T> List<T> lista(JsonObject respuesta, Conversor<T> conversor) {
        JsonElement datos = respuesta.get("datos");
        if (datos == null || !datos.isJsonArray()) {
            throw ilegible(null);
        }
        JsonArray elementos = datos.getAsJsonArray();
        List<T> resultado = new ArrayList<>(elementos.size());
        try {
            for (JsonElement elemento : elementos) {
                resultado.add(conversor.convertir(elemento.getAsJsonObject()));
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

    private JsonObject llamar(String metodo, String ruta, String cuerpo, AccesoMashup acceso) {
        RespuestaHttp respuesta;
        try {
            respuesta = transporte.enviar(metodo, ruta, cuerpo,
                    acceso == null ? null : autorizacionBasic(acceso.getUsuario(), acceso.getClave()));
        } catch (IOException e) {
            throw new ExcepcionServicio(ExcepcionServicio.RED, ExcepcionServicio.MENSAJE_RED, e);
        }
        JsonObject envoltura = leer(respuesta);
        if (!ESTADO_OK.equals(texto(envoltura, "estado"))) {
            String mensaje = texto(envoltura, "mensaje");
            throw new ExcepcionServicio(texto(envoltura, "codigo"),
                    mensaje == null || mensaje.trim().isEmpty() ? ExcepcionServicio.MENSAJE_SRV_000 : mensaje);
        }
        return envoltura;
    }

    private static JsonObject leer(RespuestaHttp respuesta) {
        String cuerpo = respuesta.cuerpo();
        try {
            JsonElement json = cuerpo == null || cuerpo.trim().isEmpty() ? null : JsonParser.parseString(cuerpo);
            if (json != null && json.isJsonObject() && json.getAsJsonObject().has("estado")) {
                return json.getAsJsonObject();
            }
        } catch (JsonParseException e) {
            // se informa abajo
        }
        throw new ExcepcionServicio(ExcepcionServicio.SRV_000,
                ExcepcionServicio.MENSAJE_SRV_000 + " (HTTP " + respuesta.codigo() + ")");
    }
}
