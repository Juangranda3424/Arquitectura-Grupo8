package ec.edu.monster.mashup.api;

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
import ec.edu.monster.mashup.modelo.UsuarioSesion;
import java.util.List;

/**
 * Servicios del Mashup en el servidor REST ({@code /api/mashup/...}). El servidor no guarda sesión: cada operación
 * lleva las credenciales del usuario ({@link AccesoMashup}). Todas las operaciones lanzan {@link ExcepcionMashup}
 * si el servidor responde con un error o no responde.
 */
public interface ClienteMashup {

    /** Valida las credenciales y devuelve los datos de la sesión (nunca la clave). */
    UsuarioSesion login(String usuario, String clave);

    PerfilCliente perfil(AccesoMashup acceso);

    List<CuentaResumen> cuentas(AccesoMashup acceso);

    List<MovimientoDetalle> movimientos(AccesoMashup acceso, String idCuenta);

    ResultadoOperacion depositar(AccesoMashup acceso, String idCuenta, String valor);

    ResultadoOperacion retirar(AccesoMashup acceso, String idCuenta, String valor);

    /** Convierte el saldo de una cuenta propia a otra moneda (consulta informativa). */
    Conversion convertirCuenta(AccesoMashup acceso, String idCuenta, String destino);

    /** Convierte un importe entre dos monedas (consulta informativa). */
    Conversion convertirImporte(AccesoMashup acceso, String importe, String origen, String destino);

    List<AgenciaMapa> agencias(AccesoMashup acceso);

    List<ComercioResumen> comercios(AccesoMashup acceso);

    /** Registra el comercio y devuelve la lista actualizada. */
    List<ComercioResumen> registrarComercio(AccesoMashup acceso, SolicitudComercio solicitud);

    /** Código QR vigente del comercio (se crea si no tiene). */
    ImagenQr generarQr(AccesoMashup acceso, String idComercio);

    ImagenQr qr(AccesoMashup acceso, String idQr);

    DatosComercio identificarComercio(AccesoMashup acceso, String token);

    /** @return la referencia del pago; repetir la misma {@code clave} devuelve la misma referencia sin cobrar de nuevo */
    String pagar(AccesoMashup acceso, String idCuenta, String token, String importe, String clave);

    PagoDetalle comprobante(AccesoMashup acceso, String referencia);

    List<PagoDetalle> historialPagos(AccesoMashup acceso);
}
