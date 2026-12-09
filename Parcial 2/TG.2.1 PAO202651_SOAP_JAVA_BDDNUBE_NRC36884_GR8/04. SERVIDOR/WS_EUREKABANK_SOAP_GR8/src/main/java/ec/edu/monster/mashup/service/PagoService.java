package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.CodigoQR;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.DatosComercio;
import ec.edu.monster.mashup.model.Establecimiento;
import ec.edu.monster.mashup.model.Movimiento;
import ec.edu.monster.mashup.model.Pago;
import ec.edu.monster.mashup.model.PagoDetalle;
import ec.edu.monster.mashup.model.TipoMovimiento;
import ec.edu.monster.mashup.repository.CodigoQRRepository;
import ec.edu.monster.mashup.repository.CuentaRepository;
import ec.edu.monster.mashup.repository.MovimientoRepository;
import ec.edu.monster.mashup.repository.PagoRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import org.hibernate.exception.ConstraintViolationException;

/** Reglas RN01–RN12 de los pagos QR (RN01, la sesión, la aplica el filtro). */
public class PagoService {

    static final String TOKEN_INVALIDO = "Código QR no válido";
    static final String QR_INEXISTENTE = "El código QR no existe";
    static final String QR_INACTIVO = "El código QR está inactivo";
    static final String QR_EXPIRADO = "El código QR ha expirado";
    static final String COMERCIO_INACTIVO = "El establecimiento no está activo";
    static final String CUENTA_AJENA = "La cuenta de origen no existe";
    static final String MISMA_CUENTA = "Las cuentas de origen y destino no pueden ser la misma";
    static final String CUENTA_INACTIVA = "La cuenta de origen no está activa";
    static final String RECEPTORA_NO_DISPONIBLE = "La cuenta del establecimiento no está disponible";
    static final String MONEDA_DISTINTA = "Las monedas de las cuentas no coinciden";
    static final String MONEDA_NO_HABILITADA = "Solo se permiten pagos en USD";
    static final String SOLICITUD_USADA = "Esta solicitud de pago ya fue utilizada";

    private static final String MONEDA = "USD";
    private static final String PREFIJO = "EUREKABANK|PAY|";
    private static final Pattern UUID_TEXTO = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

    private final CodigoQRRepository codigos;
    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;
    private final PagoRepository pagos;
    private final Transaccional transaccional;
    private final Clock reloj;

    public PagoService(CodigoQRRepository codigos, CuentaRepository cuentas,
            MovimientoRepository movimientos, PagoRepository pagos,
            Transaccional transaccional, Clock reloj) {
        this.codigos = codigos;
        this.cuentas = cuentas;
        this.movimientos = movimientos;
        this.pagos = pagos;
        this.transaccional = transaccional;
        this.reloj = reloj;
    }

    /** Acepta el contenido completo del QR o solo el token. */
    public static String leerToken(String texto) {
        String token = texto == null ? "" : texto.trim();
        if (token.startsWith(PREFIJO)) {
            token = token.substring(PREFIJO.length());
        }
        token = token.toLowerCase(Locale.ROOT);
        if (!UUID_TEXTO.matcher(token).matches()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, TOKEN_INVALIDO);
        }
        return token;
    }

    /** Identifica el comercio. No autoriza ni ejecuta ningún pago. */
    public DatosComercio identificar(String token) {
        return transaccional.ejecutar(em -> {
            Establecimiento comercio = codigoUtilizable(em, token).getEstablecimiento();
            return new DatosComercio(comercio.getNombre(), comercio.getRuc(), comercio.getDireccion());
        });
    }

    /**
     * Débito, crédito, pago y movimientos en una sola transacción.
     *
     * @param clave clave de idempotencia generada por el servidor
     * @return referencia del pago; repetir la misma solicitud devuelve la misma
     */
    public String pagar(Long idCliente, Long idCuenta, String token, BigDecimal importe, String clave) {
        CuentaService.validarValor(importe);
        if (idCuenta == null) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, CUENTA_AJENA);
        }
        try {
            return transaccional.ejecutar(em -> pagos.buscarPorClave(em, clave)
                    .map(previo -> repetido(previo, idCliente, idCuenta, importe))
                    .orElseGet(() -> procesar(em, idCliente, idCuenta, token, importe, clave)));
        } catch (ConstraintViolationException e) {
            // Dos envíos simultáneos: la restricción única dejó pasar solo uno
            return transaccional.ejecutar(em -> pagos.buscarPorClave(em, clave))
                    .map(previo -> repetido(previo, idCliente, idCuenta, importe))
                    .orElseThrow(() -> e);
        }
    }

    public PagoDetalle comprobante(Long idCliente, String referencia) {
        return pagos.buscarPorReferencia(idCliente, referencia)
                .filter(p -> "CONFIRMADO".equals(p.getEstado()))
                .map(PagoService::detalle)
                .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, "El comprobante no está disponible"));
    }

    public List<PagoDetalle> historial(Long idCliente) {
        return pagos.listarPorCliente(idCliente).stream().map(PagoService::detalle).toList();
    }

    private String repetido(Pago previo, Long idCliente, Long idCuenta, BigDecimal importe) {
        boolean mismaSolicitud = previo.getCliente().getIdCliente().equals(idCliente)
                && previo.getCuentaOrigen().getIdCuenta().equals(idCuenta)
                && previo.getImporte().compareTo(importe) == 0;
        if (!mismaSolicitud) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.CONFLICTO, SOLICITUD_USADA);
        }
        return previo.getReferencia();
    }

    private String procesar(EntityManager em, Long idCliente, Long idCuenta, String token,
            BigDecimal importe, String clave) {
        CodigoQR codigo = codigoUtilizable(em, token);
        Establecimiento comercio = codigo.getEstablecimiento();
        Long idDestino = comercio.getCuentaReceptora().getIdCuenta();
        if (idCuenta.equals(idDestino)) {
            throw new ExcepcionNegocio(MISMA_CUENTA);
        }

        // Bloqueo en orden ascendente para que dos pagos cruzados no se bloqueen entre sí
        boolean origenPrimero = idCuenta < idDestino;
        Optional<Cuenta> primera = cuentas.buscarParaActualizar(em, origenPrimero ? idCuenta : idDestino);
        Optional<Cuenta> segunda = cuentas.buscarParaActualizar(em, origenPrimero ? idDestino : idCuenta);
        Cuenta origen = (origenPrimero ? primera : segunda)
                .filter(c -> c.getCliente().getIdCliente().equals(idCliente))
                .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, CUENTA_AJENA));
        Cuenta destino = (origenPrimero ? segunda : primera)
                .orElseThrow(() -> new ExcepcionNegocio(RECEPTORA_NO_DISPONIBLE));
        validarCuentas(origen, destino);

        BigDecimal saldoOrigen = CuentaService.calcularSaldo(
                origen.getSaldo(), importe, TipoMovimiento.PAGO_QR_SALIDA);
        BigDecimal saldoDestino = CuentaService.calcularSaldo(
                destino.getSaldo(), importe, TipoMovimiento.PAGO_QR_ENTRADA);
        origen.setSaldo(saldoOrigen);
        destino.setSaldo(saldoDestino);

        String referencia = "EB-" + UUID.randomUUID();
        Pago pago = new Pago();
        pago.setReferencia(referencia);
        pago.setCliente(em.getReference(Cliente.class, idCliente));
        pago.setCuentaOrigen(origen);
        pago.setEstablecimiento(comercio);
        pago.setCodigoQR(codigo);
        pago.setImporte(importe);
        pago.setMoneda(origen.getMoneda());
        pago.setEstado("CONFIRMADO");
        pago.setClaveIdempotencia(clave);
        pago.setFechaPago(LocalDateTime.now(reloj));
        pagos.guardar(em, pago);

        movimientos.guardar(em, movimiento(origen, TipoMovimiento.PAGO_QR_SALIDA, importe,
                "Pago QR a " + comercio.getNombre(), saldoOrigen));
        movimientos.guardar(em, movimiento(destino, TipoMovimiento.PAGO_QR_ENTRADA, importe,
                "Pago recibido: " + referencia, saldoDestino));
        return referencia;
    }

    private CodigoQR codigoUtilizable(EntityManager em, String token) {
        CodigoQR codigo = codigos.buscarPorToken(em, token)
                .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, QR_INEXISTENTE));
        if (!"ACTIVO".equals(codigo.getEstado())) {
            throw new ExcepcionNegocio(QR_INACTIVO);
        }
        if (codigo.getFechaExpiracion() != null
                && !codigo.getFechaExpiracion().isAfter(LocalDateTime.now(reloj))) {
            throw new ExcepcionNegocio(QR_EXPIRADO);
        }
        if (!"ACTIVO".equals(codigo.getEstablecimiento().getEstado())) {
            throw new ExcepcionNegocio(COMERCIO_INACTIVO);
        }
        return codigo;
    }

    private static void validarCuentas(Cuenta origen, Cuenta destino) {
        if (!"ACTIVA".equals(origen.getEstado())) {
            throw new ExcepcionNegocio(CUENTA_INACTIVA);
        }
        if (!"ACTIVA".equals(destino.getEstado())) {
            throw new ExcepcionNegocio(RECEPTORA_NO_DISPONIBLE);
        }
        if (!origen.getMoneda().equals(destino.getMoneda())) {
            throw new ExcepcionNegocio(MONEDA_DISTINTA);
        }
        if (!MONEDA.equals(origen.getMoneda())) {
            throw new ExcepcionNegocio(MONEDA_NO_HABILITADA);
        }
    }

    private static Movimiento movimiento(Cuenta cuenta, TipoMovimiento tipo, BigDecimal valor,
            String descripcion, BigDecimal saldo) {
        Movimiento movimiento = new Movimiento();
        movimiento.setCuenta(cuenta);
        movimiento.setTipo(tipo.name());
        movimiento.setValor(valor);
        movimiento.setDescripcion(descripcion);
        movimiento.setSaldoResultante(saldo);
        return movimiento;
    }

    private static PagoDetalle detalle(Pago p) {
        return new PagoDetalle(p.getReferencia(), p.getCliente().getNombreCompleto(),
                p.getEstablecimiento().getNombre(), p.getImporte(), p.getMoneda(),
                p.getCuentaOrigen().getNumeroCuenta(), p.getEstado(), p.getFechaPago());
    }
}
