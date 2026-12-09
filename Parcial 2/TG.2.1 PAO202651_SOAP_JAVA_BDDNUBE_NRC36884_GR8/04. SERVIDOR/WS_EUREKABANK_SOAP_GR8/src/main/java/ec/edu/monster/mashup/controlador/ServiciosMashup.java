package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.config.Transaccional;
import ec.edu.monster.mashup.integration.FrankfurterClient;
import ec.edu.monster.mashup.integration.QRGenerator;
import ec.edu.monster.mashup.repository.AgenciaRepository;
import ec.edu.monster.mashup.repository.ClienteRepository;
import ec.edu.monster.mashup.repository.CodigoQRRepository;
import ec.edu.monster.mashup.repository.CuentaRepository;
import ec.edu.monster.mashup.repository.EstablecimientoRepository;
import ec.edu.monster.mashup.repository.MovimientoRepository;
import ec.edu.monster.mashup.repository.PagoRepository;
import ec.edu.monster.mashup.repository.UsuarioRepository;
import ec.edu.monster.mashup.service.AgenciaService;
import ec.edu.monster.mashup.service.AutenticacionService;
import ec.edu.monster.mashup.service.ClienteService;
import ec.edu.monster.mashup.service.ControlIntentos;
import ec.edu.monster.mashup.service.ConversionService;
import ec.edu.monster.mashup.service.CuentaService;
import ec.edu.monster.mashup.service.EstablecimientoService;
import ec.edu.monster.mashup.service.PagoService;
import ec.edu.monster.mashup.service.QRService;
import java.time.Clock;

/**
 * Los servicios del Mashup, armados una sola vez. Se comparten entre peticiones: en particular
 * {@link ControlIntentos} guarda en memoria los fallos de acceso y debe ser único.
 */
public record ServiciosMashup(
        AutenticacionService autenticacion,
        ClienteService clientes,
        CuentaService cuentas,
        ConversionService conversiones,
        AgenciaService agencias,
        EstablecimientoService establecimientos,
        QRService codigosQr,
        PagoService pagos,
        QRGenerator generadorQr) {

    private static ServiciosMashup compartidos;

    /** Los servicios de producción: JPA, Frankfurter y ZXing. */
    public static synchronized ServiciosMashup compartidos() {
        if (compartidos == null) {
            compartidos = armar();
        }
        return compartidos;
    }

    private static ServiciosMashup armar() {
        Clock reloj = Clock.systemDefaultZone();
        Transaccional transaccional = new Transaccional();
        CuentaRepository cuentas = new CuentaRepository();
        MovimientoRepository movimientos = new MovimientoRepository();
        CodigoQRRepository codigos = new CodigoQRRepository();
        EstablecimientoRepository establecimientos = new EstablecimientoRepository();
        return new ServiciosMashup(
                new AutenticacionService(new UsuarioRepository(), new ControlIntentos(Clock.systemUTC())),
                new ClienteService(new ClienteRepository()),
                new CuentaService(cuentas, movimientos, transaccional),
                new ConversionService(new FrankfurterClient()),
                new AgenciaService(new AgenciaRepository()),
                new EstablecimientoService(establecimientos, codigos, transaccional, reloj),
                new QRService(codigos, establecimientos, transaccional, reloj),
                new PagoService(codigos, cuentas, movimientos, new PagoRepository(), transaccional, reloj),
                new QRGenerator());
    }
}
