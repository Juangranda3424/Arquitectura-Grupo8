package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.model.CodigoQR;
import ec.edu.monster.mashup.model.ContenidoQR;
import ec.edu.monster.mashup.model.Establecimiento;
import ec.edu.monster.mashup.repository.CodigoQRRepository;
import ec.edu.monster.mashup.repository.EstablecimientoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public class QRService {

    static final String COMERCIO_NO_DISPONIBLE = "El comercio no está disponible";

    private final CodigoQRRepository codigos;
    private final EstablecimientoRepository establecimientos;
    private final Transaccional transaccional;
    private final Clock reloj;

    public QRService(CodigoQRRepository codigos, EstablecimientoRepository establecimientos,
            Transaccional transaccional, Clock reloj) {
        this.codigos = codigos;
        this.establecimientos = establecimientos;
        this.transaccional = transaccional;
        this.reloj = reloj;
    }

    /**
     * Devuelve el código vigente del comercio o crea uno si no tiene.
     *
     * @return identificador del código
     */
    public Long generar(Long idComercio) {
        if (idComercio == null) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, COMERCIO_NO_DISPONIBLE);
        }
        return transaccional.ejecutar(em -> {
            Establecimiento comercio = establecimientos.buscarPorId(em, idComercio)
                    .filter(e -> "ACTIVO".equals(e.getEstado()))
                    .orElseThrow(() -> new ExcepcionNegocio(ExcepcionNegocio.Tipo.NO_ENCONTRADO, COMERCIO_NO_DISPONIBLE));
            Optional<CodigoQR> vigente =
                    codigos.buscarVigentePorComercio(em, idComercio, LocalDateTime.now(reloj));
            if (vigente.isPresent()) {
                return vigente.get().getIdQR();
            }
            CodigoQR codigo = new CodigoQR();
            codigo.setEstablecimiento(comercio);
            codigo.setToken(UUID.randomUUID().toString());
            codigo.setEstado("ACTIVO");
            codigo.setFechaCreacion(LocalDateTime.now(reloj));
            codigos.guardar(em, codigo);
            return codigo.getIdQR();
        });
    }

    /** Texto a codificar; vacío si el código o su comercio no están vigentes. */
    public Optional<String> contenido(Long idQR) {
        return codigos.buscarVigentePorId(idQR, LocalDateTime.now(reloj))
                .filter(q -> "ACTIVO".equals(q.getEstablecimiento().getEstado()))
                .map(q -> ContenidoQR.de(q.getToken()));
    }
}
