package ec.edu.monster.mashup.integration;

/** Fallo al consultar un servicio externo. */
public class ExcepcionProveedor extends RuntimeException {

    private final boolean monedaNoAdmitida;

    private ExcepcionProveedor(String mensaje, boolean monedaNoAdmitida, Throwable causa) {
        super(mensaje, causa);
        this.monedaNoAdmitida = monedaNoAdmitida;
    }

    public static ExcepcionProveedor monedaNoAdmitida(String detalle) {
        return new ExcepcionProveedor(detalle, true, null);
    }

    public static ExcepcionProveedor noDisponible(String detalle, Throwable causa) {
        return new ExcepcionProveedor(detalle, false, causa);
    }

    public boolean isMonedaNoAdmitida() {
        return monedaNoAdmitida;
    }
}
