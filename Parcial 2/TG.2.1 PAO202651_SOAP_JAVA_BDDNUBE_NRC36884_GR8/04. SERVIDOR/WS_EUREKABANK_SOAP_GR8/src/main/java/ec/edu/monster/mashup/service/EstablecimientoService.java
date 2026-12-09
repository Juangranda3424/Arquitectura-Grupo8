package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.Cliente;
import ec.edu.monster.mashup.model.CodigoQR;
import ec.edu.monster.mashup.model.ComercioResumen;
import ec.edu.monster.mashup.model.Cuenta;
import ec.edu.monster.mashup.model.Establecimiento;
import ec.edu.monster.mashup.model.SolicitudComercio;
import ec.edu.monster.mashup.repository.CodigoQRRepository;
import ec.edu.monster.mashup.repository.EstablecimientoRepository;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.hibernate.exception.ConstraintViolationException;

public class EstablecimientoService {

    static final String RUC_INVALIDO = "El RUC debe tener 13 dígitos";
    static final String RUC_REPETIDO = "Ya existe un titular registrado con ese RUC";
    static final String CORREO_INVALIDO = "Ingrese un correo válido de máximo 120 caracteres";
    static final String CORREO_REPETIDO = "Ya existe un titular registrado con ese correo";
    static final String TELEFONO_INVALIDO = "El teléfono debe tener entre 7 y 15 dígitos";
    static final String REGISTRO_REPETIDO = "Los datos coinciden con un registro existente";

    private static final Pattern RUC = Pattern.compile("\\d{13}");
    private static final Pattern TELEFONO = Pattern.compile("\\d{7,15}");
    private static final Pattern CORREO = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final EstablecimientoRepository establecimientos;
    private final CodigoQRRepository codigos;
    private final Transaccional transaccional;
    private final Clock reloj;

    public EstablecimientoService(EstablecimientoRepository establecimientos, CodigoQRRepository codigos,
            Transaccional transaccional, Clock reloj) {
        this.establecimientos = establecimientos;
        this.codigos = codigos;
        this.transaccional = transaccional;
        this.reloj = reloj;
    }

    public List<ComercioResumen> listar() {
        // Si un comercio tiene varios códigos vigentes, queda el más reciente
        Map<Long, CodigoQR> vigentes = codigos.listarVigentes(LocalDateTime.now(reloj)).stream()
                .collect(Collectors.toMap(q -> q.getEstablecimiento().getIdEstablecimiento(),
                        Function.identity(), (anterior, nuevo) -> nuevo));
        return establecimientos.listar().stream()
                .map(e -> {
                    CodigoQR qr = "ACTIVO".equals(e.getEstado()) ? vigentes.get(e.getIdEstablecimiento()) : null;
                    return new ComercioResumen(e.getIdEstablecimiento(), e.getNombre(), e.getRuc(),
                            e.getCuentaReceptora().getNumeroCuenta(), e.getEstado(),
                            qr == null ? null : qr.getIdQR(), qr == null ? null : qr.getToken());
                })
                .toList();
    }

    /** Crea titular, cuenta receptora y comercio en una sola transacción. */
    public void registrar(SolicitudComercio solicitud) {
        // El nombre se limita a 80 porque también es el nombre del titular
        String nombre = obligatorio(solicitud.nombre(), "nombre", 80);
        String ruc = obligatorio(solicitud.ruc(), "RUC", 13);
        String direccion = obligatorio(solicitud.direccion(), "dirección", 200);
        String correo = solicitud.correo() == null ? "" : solicitud.correo().trim();
        String telefono = solicitud.telefono() == null ? "" : solicitud.telefono().trim();
        if (!RUC.matcher(ruc).matches()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, RUC_INVALIDO);
        }
        if (correo.length() > 120 || !CORREO.matcher(correo).matches()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, CORREO_INVALIDO);
        }
        if (!telefono.isEmpty() && !TELEFONO.matcher(telefono).matches()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, TELEFONO_INVALIDO);
        }
        try {
            transaccional.ejecutar(em -> {
                crear(em, nombre, ruc, direccion, telefono.isEmpty() ? null : telefono, correo);
                return null;
            });
        } catch (ConstraintViolationException e) {
            // Otro registro simultáneo ganó entre la comprobación y la inserción
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.CONFLICTO, REGISTRO_REPETIDO);
        }
    }

    private void crear(EntityManager em, String nombre, String ruc, String direccion,
            String telefono, String correo) {
        if (establecimientos.existeRuc(em, ruc)) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.CONFLICTO, RUC_REPETIDO);
        }
        if (establecimientos.existeCorreo(em, correo)) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.CONFLICTO, CORREO_REPETIDO);
        }
        Cliente titular = new Cliente();
        titular.setIdentificacion(ruc);
        titular.setNombre(nombre);
        titular.setApellido("Comercio");
        titular.setCorreo(correo);
        titular.setTelefono(telefono);

        Cuenta cuenta = new Cuenta();
        cuenta.setCliente(titular);
        cuenta.setNumeroCuenta(numeroDisponible(em));
        cuenta.setTipo("COMERCIAL");
        cuenta.setSaldo(BigDecimal.ZERO.setScale(2));
        cuenta.setMoneda("USD");
        cuenta.setEstado("ACTIVA");

        Establecimiento comercio = new Establecimiento();
        comercio.setNombre(nombre);
        comercio.setRuc(ruc);
        comercio.setDireccion(direccion);
        comercio.setTelefono(telefono);
        comercio.setCorreo(correo);
        comercio.setCuentaReceptora(cuenta);
        comercio.setEstado("ACTIVO");

        establecimientos.guardar(em, titular, cuenta, comercio);
    }

    /** Cuentas comerciales: prefijo 99 y nueve dígitos al azar. */
    private String numeroDisponible(EntityManager em) {
        String numero;
        do {
            numero = "99" + String.format("%09d", ALEATORIO.nextInt(1_000_000_000));
        } while (establecimientos.existeNumeroCuenta(em, numero));
        return numero;
    }

    private static String obligatorio(String valor, String campo, int maximo) {
        String texto = valor == null ? "" : valor.trim();
        if (texto.isEmpty()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, "El campo " + campo + " es obligatorio");
        }
        if (texto.length() > maximo) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, "El campo " + campo + " admite máximo " + maximo + " caracteres");
        }
        return texto;
    }
}
