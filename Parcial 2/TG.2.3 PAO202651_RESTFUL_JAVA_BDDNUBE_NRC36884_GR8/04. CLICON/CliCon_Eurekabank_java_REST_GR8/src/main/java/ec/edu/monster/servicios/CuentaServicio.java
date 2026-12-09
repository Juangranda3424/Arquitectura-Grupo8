package ec.edu.monster.servicios;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.api.TransaccionCliente;

/**
 * Depósito, retiro y transferencia. Cada operación recibe solo la(s) cuenta(s) y el importe tal como los escribió el
 * usuario: aquí se preparan (recorte y punto decimal), se agregan las credenciales del empleado de la sesión y se
 * verifica la envoltura. Los formatos y las reglas de negocio las valida el servidor y se muestra su mensaje.
 *
 * <p>Cada método lanza {@link ec.edu.monster.excepciones.ExcepcionServicio} con el código y el mensaje del servidor
 * si la operación no se realizó, {@code RED} si no hay respuesta o {@code SRV-000} si es ilegible.
 */
public class CuentaServicio extends ServicioConSesion {

    private final TransaccionCliente cliente;

    public CuentaServicio(TransaccionCliente cliente, Sesion sesion) {
        super(sesion);
        this.cliente = cliente;
    }

    public RespuestaDepositoDto depositar(String codigoCuenta, String importe) {
        exigirSesion();
        return verificar(cliente.realizarDeposito(texto(codigoCuenta), importe(importe),
                sesion.getUsuario(), sesion.getClave()));
    }

    public RespuestaRetiroDto retirar(String codigoCuenta, String importe) {
        exigirSesion();
        return verificar(cliente.realizarRetiro(texto(codigoCuenta), importe(importe),
                sesion.getUsuario(), sesion.getClave()));
    }

    public RespuestaTransferenciaDto transferir(String cuentaOrigen, String cuentaDestino, String importe) {
        exigirSesion();
        return verificar(cliente.realizarTransferencia(texto(cuentaOrigen), texto(cuentaDestino), importe(importe),
                sesion.getUsuario(), sesion.getClave()));
    }
}
