package ec.edu.monster.api;

import ec.edu.monster.dto.RespuestaMovimientosDto;

/** Implementación REST de {@link ReporteCliente}: {@code GET cuentas/{codigo}/movimientos} con {@code Authorization: Basic}. */
public final class ReporteClienteApi implements ReporteCliente {

    private final Transporte transporte;

    public ReporteClienteApi(Transporte transporte) {
        this.transporte = transporte;
    }

    /** Cliente listo para usar, hacia la URL de {@link ConfiguracionApi#urlBase()}. */
    public static ReporteCliente crear() {
        return new ReporteClienteApi(TransporteHttp.crear());
    }

    @Override
    public RespuestaMovimientosDto obtenerMovimientos(String codigoCuenta, String usuarioEmpleado,
            String claveEmpleado) {
        return TraductorApi.llamar(transporte, "GET", "cuentas/" + TraductorApi.codificar(codigoCuenta) + "/movimientos",
                null, TraductorApi.autorizacionBasic(usuarioEmpleado, claveEmpleado), RespuestaMovimientosDto.class);
    }
}
