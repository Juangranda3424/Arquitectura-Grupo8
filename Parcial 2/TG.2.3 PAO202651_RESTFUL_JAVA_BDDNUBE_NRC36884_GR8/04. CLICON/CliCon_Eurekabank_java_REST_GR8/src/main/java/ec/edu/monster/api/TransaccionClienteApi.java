package ec.edu.monster.api;

import ec.edu.monster.dto.RespuestaDepositoDto;
import ec.edu.monster.dto.RespuestaRetiroDto;
import ec.edu.monster.dto.RespuestaTransferenciaDto;

/**
 * Implementación REST de {@link TransaccionCliente}: subrecursos de {@code cuentas/{codigo}} con las credenciales del
 * empleado en la cabecera {@code Authorization: Basic} (nunca en la URL ni en el cuerpo).
 */
public final class TransaccionClienteApi implements TransaccionCliente {

    private final Transporte transporte;

    public TransaccionClienteApi(Transporte transporte) {
        this.transporte = transporte;
    }

    /** Cliente listo para usar, hacia la URL de {@link ConfiguracionApi#urlBase()}. */
    public static TransaccionCliente crear() {
        return new TransaccionClienteApi(TransporteHttp.crear());
    }

    @Override
    public RespuestaDepositoDto realizarDeposito(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado) {
        return TraductorApi.llamar(transporte, "POST", "cuentas/" + TraductorApi.codificar(codigoCuenta) + "/depositos",
                TraductorApi.cuerpo("importe", importe), TraductorApi.autorizacionBasic(usuarioEmpleado, claveEmpleado),
                RespuestaDepositoDto.class);
    }

    @Override
    public RespuestaRetiroDto realizarRetiro(String codigoCuenta, String importe, String usuarioEmpleado,
            String claveEmpleado) {
        return TraductorApi.llamar(transporte, "POST", "cuentas/" + TraductorApi.codificar(codigoCuenta) + "/retiros",
                TraductorApi.cuerpo("importe", importe), TraductorApi.autorizacionBasic(usuarioEmpleado, claveEmpleado),
                RespuestaRetiroDto.class);
    }

    @Override
    public RespuestaTransferenciaDto realizarTransferencia(String cuentaOrigen, String cuentaDestino, String importe,
            String usuarioEmpleado, String claveEmpleado) {
        return TraductorApi.llamar(transporte, "POST",
                "cuentas/" + TraductorApi.codificar(cuentaOrigen) + "/transferencias",
                TraductorApi.cuerpo("cuentaDestino", cuentaDestino, "importe", importe),
                TraductorApi.autorizacionBasic(usuarioEmpleado, claveEmpleado), RespuestaTransferenciaDto.class);
    }
}
