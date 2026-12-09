package ec.edu.monster.mashup;

import ec.edu.monster.mashup.api.ClienteMashup;
import ec.edu.monster.mashup.modelo.AccesoMashup;
import ec.edu.monster.mashup.modelo.AgenciaMapa;
import ec.edu.monster.mashup.modelo.ComercioResumen;
import ec.edu.monster.mashup.modelo.Conversion;
import ec.edu.monster.mashup.modelo.CuentaResumen;
import ec.edu.monster.mashup.modelo.DatosComercio;
import ec.edu.monster.mashup.modelo.ImagenQr;
import ec.edu.monster.mashup.modelo.MovimientoDetalle;
import ec.edu.monster.mashup.modelo.PagoDetalle;
import ec.edu.monster.mashup.modelo.PerfilCliente;
import ec.edu.monster.mashup.modelo.ResultadoOperacion;
import ec.edu.monster.mashup.modelo.SolicitudComercio;
import ec.edu.monster.mashup.modelo.UsuarioMashup;

import java.util.ArrayList;
import java.util.List;

/**
 * Cliente del Mashup para las pruebas: no hace nada y falla si una prueba usa una operación que no preparó. Cada prueba
 * sobrescribe solo lo que necesita. Registra las llamadas (nombre y argumentos) para verificar qué se pidió al servidor.
 */
public class ClienteMashupFalso implements ClienteMashup {

    /** Llamadas recibidas, en orden: {@code cuentas(jperez)}, {@code depositar(7,50)}... */
    public final List<String> llamadas = new ArrayList<>();
    /** Credenciales de la última operación autenticada. */
    public AccesoMashup ultimoAcceso;

    protected void registrar(String llamada, AccesoMashup acceso) {
        llamadas.add(llamada);
        if (acceso != null) {
            ultimoAcceso = acceso;
        }
    }

    private static UnsupportedOperationException noPreparada(String operacion) {
        return new UnsupportedOperationException("La prueba no preparó " + operacion);
    }

    @Override
    public UsuarioMashup login(String usuario, String clave) {
        throw noPreparada("login");
    }

    @Override
    public PerfilCliente perfil(AccesoMashup acceso) {
        throw noPreparada("perfil");
    }

    @Override
    public List<CuentaResumen> cuentas(AccesoMashup acceso) {
        throw noPreparada("cuentas");
    }

    @Override
    public List<MovimientoDetalle> movimientos(AccesoMashup acceso, String idCuenta) {
        throw noPreparada("movimientos");
    }

    @Override
    public ResultadoOperacion depositar(AccesoMashup acceso, String idCuenta, String valor) {
        throw noPreparada("depositar");
    }

    @Override
    public ResultadoOperacion retirar(AccesoMashup acceso, String idCuenta, String valor) {
        throw noPreparada("retirar");
    }

    @Override
    public Conversion convertirCuenta(AccesoMashup acceso, String idCuenta, String destino) {
        throw noPreparada("convertirCuenta");
    }

    @Override
    public Conversion convertirImporte(AccesoMashup acceso, String importe, String origen, String destino) {
        throw noPreparada("convertirImporte");
    }

    @Override
    public List<AgenciaMapa> agencias(AccesoMashup acceso) {
        throw noPreparada("agencias");
    }

    @Override
    public List<ComercioResumen> comercios(AccesoMashup acceso) {
        throw noPreparada("comercios");
    }

    @Override
    public List<ComercioResumen> registrarComercio(AccesoMashup acceso, SolicitudComercio solicitud) {
        throw noPreparada("registrarComercio");
    }

    @Override
    public ImagenQr generarQr(AccesoMashup acceso, String idComercio) {
        throw noPreparada("generarQr");
    }

    @Override
    public ImagenQr qr(AccesoMashup acceso, String idQr) {
        throw noPreparada("qr");
    }

    @Override
    public DatosComercio identificarComercio(AccesoMashup acceso, String token) {
        throw noPreparada("identificarComercio");
    }

    @Override
    public String pagar(AccesoMashup acceso, String idCuenta, String token, String importe, String clave) {
        throw noPreparada("pagar");
    }

    @Override
    public PagoDetalle comprobante(AccesoMashup acceso, String referencia) {
        throw noPreparada("comprobante");
    }

    @Override
    public List<PagoDetalle> historialPagos(AccesoMashup acceso) {
        throw noPreparada("historialPagos");
    }
}
