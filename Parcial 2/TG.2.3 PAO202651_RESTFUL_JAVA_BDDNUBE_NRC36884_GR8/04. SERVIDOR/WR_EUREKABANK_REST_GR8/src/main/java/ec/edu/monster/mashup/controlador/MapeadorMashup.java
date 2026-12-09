package ec.edu.monster.mashup.controlador;

import ec.edu.monster.mashup.api.contrato.ContratoMashup;
import ec.edu.monster.mashup.model.AgenciaMapa;
import ec.edu.monster.mashup.model.ComercioResumen;
import ec.edu.monster.mashup.model.Conversion;
import ec.edu.monster.mashup.model.CuentaResumen;
import ec.edu.monster.mashup.model.DatosComercio;
import ec.edu.monster.mashup.model.MovimientoDetalle;
import ec.edu.monster.mashup.model.PagoDetalle;
import ec.edu.monster.mashup.model.PerfilCliente;
import ec.edu.monster.mashup.model.ResultadoOperacion;
import ec.edu.monster.mashup.model.UsuarioSesion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Convierte los objetos del dominio del Mashup en los tipos de contrato (todo dato como texto). */
public final class MapeadorMashup {

    private MapeadorMashup() {
    }

    public static ContratoMashup.Sesion sesion(UsuarioSesion u) {
        return new ContratoMashup.Sesion(String.valueOf(u.clienteId()), u.nombre(), u.rol());
    }

    public static ContratoMashup.Perfil perfil(PerfilCliente p) {
        return new ContratoMashup.Perfil(p.getNombreCompleto(), p.getIdentificacion(), p.getCorreo(),
                p.getTelefono());
    }

    public static ContratoMashup.Cuenta cuenta(CuentaResumen c) {
        return new ContratoMashup.Cuenta(String.valueOf(c.getId()), c.getNumero(), c.getTipo(),
                decimal(c.getSaldo()), c.getMoneda(), c.getEstado());
    }

    public static ContratoMashup.Movimiento movimiento(MovimientoDetalle m) {
        return new ContratoMashup.Movimiento(fecha(m.getFecha()), m.getTipo().name(), decimal(m.getValor()),
                m.getDescripcion(), decimal(m.getSaldoResultante()));
    }

    public static ContratoMashup.Operacion operacion(ResultadoOperacion r) {
        return new ContratoMashup.Operacion(r.getTipo().name(), decimal(r.getValor()),
                decimal(r.getSaldoAnterior()), decimal(r.getSaldoNuevo()), r.getNumeroCuenta(), r.getMoneda());
    }

    public static ContratoMashup.Conversion conversion(Conversion c) {
        return new ContratoMashup.Conversion(decimal(c.getImporte()), c.getOrigen(), c.getDestino(),
                decimal(c.getTasa()), c.getFecha() == null ? null : fecha(c.getFecha()),
                decimal(c.getResultado()));
    }

    public static ContratoMashup.Comercio comercio(ComercioResumen c) {
        return new ContratoMashup.Comercio(String.valueOf(c.getId()), c.getNombre(), c.getRuc(),
                c.getNumeroCuenta(), c.getEstado(), c.getIdQR() == null ? null : String.valueOf(c.getIdQR()),
                c.getToken());
    }

    public static ContratoMashup.DatosComercio datosComercio(DatosComercio d) {
        return new ContratoMashup.DatosComercio(d.getNombre(), d.getRuc(), d.getDireccion());
    }

    public static ContratoMashup.Pago pago(PagoDetalle p) {
        return new ContratoMashup.Pago(p.getReferencia(), p.getCliente(), p.getComercio(),
                decimal(p.getImporte()), p.getMoneda(), p.getCuentaOrigen(), p.getEstado(),
                p.getFecha() == null ? null : fecha(p.getFecha()));
    }

    public static ContratoMashup.Agencia agencia(AgenciaMapa a) {
        return new ContratoMashup.Agencia(String.valueOf(a.id()), a.codigo(), a.nombre(), a.direccion(),
                a.ciudad(), a.provincia(), a.telefono(), a.horario(), a.servicios(),
                decimal(a.latitud()), decimal(a.longitud()));
    }

    /** Sin notación científica ni separadores. */
    static String decimal(BigDecimal valor) {
        return valor == null ? null : valor.toPlainString();
    }

    static String fecha(LocalDateTime fecha) {
        return fecha.toString();
    }

    static String fecha(LocalDate fecha) {
        return fecha.toString();
    }
}
