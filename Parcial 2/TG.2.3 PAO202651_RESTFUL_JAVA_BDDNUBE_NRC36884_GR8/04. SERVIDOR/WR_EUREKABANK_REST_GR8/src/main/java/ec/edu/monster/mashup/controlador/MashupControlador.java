package ec.edu.monster.mashup.controlador;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.mashup.api.contrato.ContratoMashup;
import ec.edu.monster.mashup.model.CuentaResumen;
import ec.edu.monster.mashup.model.SolicitudComercio;
import ec.edu.monster.mashup.model.UsuarioSesion;
import ec.edu.monster.mashup.service.CuentaService;
import ec.edu.monster.mashup.service.ExcepcionNegocio;
import ec.edu.monster.mashup.service.PagoService;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Casos de uso del Mashup. Como el servidor no guarda sesión, cada operación autentica al usuario con
 * las credenciales de su petición (el {@link Acceso}), comprueba su rol y delega en los servicios. Las
 * reglas de acceso son las del Mashup original: las operaciones bancarias y de pago son del cliente, el
 * alta de comercios y QR es del administrador y perfil y agencias son de cualquiera.
 *
 * <p>Como el resto de controladores del servidor, nunca lanza: devuelve un {@link Resultado}.
 */
@ApplicationScoped
public class MashupControlador extends ControladorBase {

    /** Credenciales de la petición y dirección desde la que llegan (para el control de intentos). */
    public record Acceso(String usuario, String clave, String origen) {
    }

    private static final int LONGITUD_CLAVE_PAGO = 64;

    private ServiciosMashup servicios;

    /** Para CDI. Los servicios reales se arman al primer uso, no al desplegar. */
    public MashupControlador() {
    }

    /** Para pruebas, sin base de datos ni red. */
    public MashupControlador(ServiciosMashup servicios) {
        this.servicios = servicios;
    }

    private synchronized ServiciosMashup servicios() {
        if (servicios == null) {
            servicios = ServiciosMashup.compartidos();
        }
        return servicios;
    }

    // ---------------------------------------------------------------- acceso

    public Resultado<ContratoMashup.Sesion> login(String usuario, String clave, String origen) {
        return operar(() -> MapeadorMashup.sesion(
                servicios().autenticacion().autenticar(usuario, clave, origen)));
    }

    public Resultado<ContratoMashup.Perfil> perfil(Acceso acceso) {
        return operar(() -> MapeadorMashup.perfil(
                servicios().clientes().obtenerPerfil(autenticar(acceso).clienteId())));
    }

    // ---------------------------------------------------------------- banca (cliente)

    public Resultado<List<ContratoMashup.Cuenta>> cuentas(Acceso acceso) {
        return operar(() -> servicios().cuentas().listar(cliente(acceso).clienteId()).stream()
                .map(MapeadorMashup::cuenta).toList());
    }

    public Resultado<List<ContratoMashup.Movimiento>> movimientos(Acceso acceso, String idCuenta) {
        return operar(() -> servicios().cuentas().historial(cliente(acceso).clienteId(), id(idCuenta))
                .stream().map(MapeadorMashup::movimiento).toList());
    }

    public Resultado<ContratoMashup.Operacion> depositar(Acceso acceso, String idCuenta, String valor) {
        return operar(() -> {
            UsuarioSesion usuario = cliente(acceso);
            return MapeadorMashup.operacion(servicios().cuentas().depositar(
                    usuario.clienteId(), id(idCuenta), CuentaService.leerValor(valor)));
        });
    }

    public Resultado<ContratoMashup.Operacion> retirar(Acceso acceso, String idCuenta, String valor) {
        return operar(() -> {
            UsuarioSesion usuario = cliente(acceso);
            return MapeadorMashup.operacion(servicios().cuentas().retirar(
                    usuario.clienteId(), id(idCuenta), CuentaService.leerValor(valor)));
        });
    }

    /**
     * Conversión informativa (no modifica saldos): del saldo de una cuenta propia si se indica
     * {@code cuenta}; si no, de {@code importe} en la moneda {@code origen}.
     */
    public Resultado<ContratoMashup.Conversion> convertir(Acceso acceso, String cuenta, String importe,
            String origen, String destino) {
        return operar(() -> {
            UsuarioSesion usuario = cliente(acceso);
            String moneda = codigo(destino);
            if (cuenta != null && !cuenta.isBlank()) {
                CuentaResumen propia = servicios().cuentas().listar(usuario.clienteId()).stream()
                        .filter(c -> c.getId().toString().equals(cuenta.trim()))
                        .findFirst()
                        .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO,
                                "La cuenta no existe"));
                return MapeadorMashup.conversion(servicios().conversiones()
                        .convertir(propia.getSaldo(), propia.getMoneda(), moneda));
            }
            return MapeadorMashup.conversion(servicios().conversiones()
                    .convertir(CuentaService.leerValor(importe), codigo(origen), moneda));
        });
    }

    // ---------------------------------------------------------------- agencias (cualquier usuario)

    public Resultado<List<ContratoMashup.Agencia>> agencias(Acceso acceso) {
        return operar(() -> {
            autenticar(acceso);
            return servicios().agencias().disponibles().stream().map(MapeadorMashup::agencia).toList();
        });
    }

    // ---------------------------------------------------------------- comercios y QR (administrador)

    public Resultado<List<ContratoMashup.Comercio>> comercios(Acceso acceso) {
        return operar(() -> {
            administrador(acceso);
            return listarComercios();
        });
    }

    /** Registra el comercio y devuelve la lista actualizada. */
    public Resultado<List<ContratoMashup.Comercio>> registrarComercio(Acceso acceso, String nombre,
            String ruc, String direccion, String telefono, String correo) {
        return operar(() -> {
            administrador(acceso);
            servicios().establecimientos().registrar(
                    new SolicitudComercio(nombre, ruc, direccion, telefono, correo));
            return listarComercios();
        });
    }

    /** Devuelve el código vigente del comercio (o crea uno) con su imagen. */
    public Resultado<ContratoMashup.Qr> generarQr(Acceso acceso, String idComercio) {
        return operar(() -> {
            administrador(acceso);
            return qr(servicios().codigosQr().generar(id(idComercio)));
        });
    }

    public Resultado<ContratoMashup.Qr> qr(Acceso acceso, String idQr) {
        return operar(() -> {
            administrador(acceso);
            return qr(id(idQr));
        });
    }

    // ---------------------------------------------------------------- pagos QR (cliente)

    public Resultado<ContratoMashup.DatosComercio> identificarComercio(Acceso acceso, String token) {
        return operar(() -> {
            cliente(acceso);
            return MapeadorMashup.datosComercio(
                    servicios().pagos().identificar(PagoService.leerToken(token)));
        });
    }

    /**
     * @param clave clave de idempotencia; la emite el cliente web ligada a la sesión y al QR. Repetir la
     *              misma solicitud devuelve la misma referencia sin cobrar de nuevo.
     */
    public Resultado<ContratoMashup.Referencia> pagar(Acceso acceso, String idCuenta, String token,
            String importe, String clave) {
        return operar(() -> {
            UsuarioSesion usuario = cliente(acceso);
            if (clave == null || clave.isBlank() || clave.length() > LONGITUD_CLAVE_PAGO) {
                throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION,
                        "La solicitud de pago no es válida");
            }
            String referencia = servicios().pagos().pagar(usuario.clienteId(), id(idCuenta),
                    PagoService.leerToken(token), CuentaService.leerValor(importe), clave);
            return new ContratoMashup.Referencia(referencia);
        });
    }

    public Resultado<ContratoMashup.Pago> comprobante(Acceso acceso, String referencia) {
        return operar(() -> MapeadorMashup.pago(
                servicios().pagos().comprobante(cliente(acceso).clienteId(), referencia)));
    }

    public Resultado<List<ContratoMashup.Pago>> historialPagos(Acceso acceso) {
        return operar(() -> servicios().pagos().historial(cliente(acceso).clienteId()).stream()
                .map(MapeadorMashup::pago).toList());
    }

    // ---------------------------------------------------------------- apoyo

    /** Ejecuta la operación y traduce los errores de negocio del Mashup al catálogo del servidor. */
    private <T> Resultado<T> operar(Operacion<T> operacion) {
        return ejecutar(() -> {
            try {
                return operacion.ejecutar();
            } catch (ExcepcionNegocio e) {
                throw traducir(e);
            }
        });
    }

    /** Cada clase de error de negocio sale con su código del catálogo y el mensaje específico. */
    static ExcepcionMonster traducir(ExcepcionNegocio e) {
        CodigoError codigo = switch (e.getTipo()) {
            case VALIDACION -> CodigoError.DATA_001;
            case AUTENTICACION -> CodigoError.AUTH_001;
            case BLOQUEO -> CodigoError.AUTH_002;
            case NO_ENCONTRADO -> CodigoError.MSH_001;
            case CONFLICTO -> CodigoError.MSH_003;
            case OPERACION -> CodigoError.MSH_002;
            case SERVICIO_EXTERNO -> CodigoError.MSH_004;
        };
        return new ExcepcionMonster(codigo, e.getMessage());
    }

    private UsuarioSesion autenticar(Acceso acceso) {
        return servicios().autenticacion().autenticar(acceso.usuario(), acceso.clave(), acceso.origen());
    }

    private UsuarioSesion cliente(Acceso acceso) {
        UsuarioSesion usuario = autenticar(acceso);
        if (!UsuarioSesion.ROL_CLIENTE.equals(usuario.rol())) {
            throw new ExcepcionMonster(CodigoError.PERM_001);
        }
        return usuario;
    }

    private UsuarioSesion administrador(Acceso acceso) {
        UsuarioSesion usuario = autenticar(acceso);
        if (!usuario.isAdmin()) {
            throw new ExcepcionMonster(CodigoError.PERM_001);
        }
        return usuario;
    }

    private List<ContratoMashup.Comercio> listarComercios() {
        return servicios().establecimientos().listar().stream().map(MapeadorMashup::comercio).toList();
    }

    private ContratoMashup.Qr qr(Long idQr) {
        Optional<String> contenido = idQr == null ? Optional.empty() : servicios().codigosQr().contenido(idQr);
        String texto = contenido.orElseThrow(() -> new ExcepcionNegocio(
                ExcepcionNegocio.Tipo.NO_ENCONTRADO, "El código QR no está disponible"));
        byte[] png = servicios().generadorQr().generarPNG(texto);
        return new ContratoMashup.Qr(String.valueOf(idQr), texto, Base64.getEncoder().encodeToString(png));
    }

    /** Un identificador ilegible equivale a uno que no existe. */
    private static Long id(String texto) {
        try {
            return texto == null ? null : Long.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String codigo(String texto) {
        return texto == null ? null : texto.trim().toUpperCase(Locale.ROOT);
    }
}
