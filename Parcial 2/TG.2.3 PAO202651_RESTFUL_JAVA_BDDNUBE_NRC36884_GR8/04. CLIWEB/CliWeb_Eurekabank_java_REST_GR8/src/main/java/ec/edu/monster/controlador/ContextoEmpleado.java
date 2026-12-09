package ec.edu.monster.controlador;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.servicios.AutenticacionServicio;
import ec.edu.monster.servicios.CuentaServicio;
import ec.edu.monster.servicios.MovimientoServicio;
import ec.edu.monster.api.AutenticacionCliente;
import ec.edu.monster.api.ReporteCliente;
import ec.edu.monster.api.TransaccionCliente;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Todo lo que pertenece a <b>un</b> empleado conectado: su {@link Sesion} (usuario y clave) y los servicios que la
 * reciben. Se crea una vez por sesión HTTP y se guarda en ella ({@link ContextoWeb#contexto}), nunca en un objeto
 * compartido: de lo contrario el segundo empleado en entrar reemplazaría las credenciales del primero. Los clientes
 * REST, en cambio, son compartidos por toda la aplicación.
 */
public final class ContextoEmpleado {

    private final Sesion sesion = new Sesion();
    private final AutenticacionServicio autenticacion;
    private final CuentaServicio cuentas;
    private final MovimientoServicio movimientos;
    private final AtomicBoolean operacionEnCurso = new AtomicBoolean();

    ContextoEmpleado(AutenticacionCliente autenticacion, TransaccionCliente transaccion, ReporteCliente reporte) {
        this.autenticacion = new AutenticacionServicio(autenticacion, sesion);
        this.cuentas = new CuentaServicio(transaccion, sesion);
        this.movimientos = new MovimientoServicio(reporte, sesion);
    }

    public Sesion sesion() {
        return sesion;
    }

    public AutenticacionServicio autenticacion() {
        return autenticacion;
    }

    public CuentaServicio cuentas() {
        return cuentas;
    }

    public MovimientoServicio movimientos() {
        return movimientos;
    }

    /**
     * Marca el inicio de una operación que cambia saldos. Devuelve {@code false} si ya hay otra en curso en esta sesión
     * (un envío repetido): quien la recibe debe descartarla.
     */
    boolean iniciarOperacion() {
        return operacionEnCurso.compareAndSet(false, true);
    }

    void terminarOperacion() {
        operacionEnCurso.set(false);
    }
}
