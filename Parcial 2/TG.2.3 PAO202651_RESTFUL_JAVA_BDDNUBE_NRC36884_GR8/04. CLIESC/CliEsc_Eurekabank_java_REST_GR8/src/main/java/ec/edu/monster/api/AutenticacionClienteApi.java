package ec.edu.monster.api;

import ec.edu.monster.dto.RespuestaLoginDto;

/** Implementación REST de {@link AutenticacionCliente}: {@code POST auth/login} con las credenciales en el cuerpo. */
public final class AutenticacionClienteApi implements AutenticacionCliente {

    private final Transporte transporte;

    public AutenticacionClienteApi(Transporte transporte) {
        this.transporte = transporte;
    }

    /** Cliente listo para usar, hacia la URL de {@link ConfiguracionApi#urlBase()}. */
    public static AutenticacionCliente crear() {
        return new AutenticacionClienteApi(TransporteHttp.crear());
    }

    @Override
    public RespuestaLoginDto login(String usuario, String clave) {
        return TraductorApi.llamar(transporte, "POST", "auth/login",
                TraductorApi.cuerpo("usuario", usuario, "clave", clave), null, RespuestaLoginDto.class);
    }
}
