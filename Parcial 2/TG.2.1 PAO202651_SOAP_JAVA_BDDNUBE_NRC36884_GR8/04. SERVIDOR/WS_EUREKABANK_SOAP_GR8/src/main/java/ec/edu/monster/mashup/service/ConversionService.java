package ec.edu.monster.mashup.service;

import ec.edu.monster.mashup.integration.ExcepcionProveedor;
import ec.edu.monster.mashup.integration.ProveedorTasas;
import ec.edu.monster.mashup.model.Conversion;
import ec.edu.monster.mashup.model.TasaCambio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ConversionService {

    static final String IMPORTE_INVALIDO = "El importe no puede ser negativo";
    static final String MONEDA_INVALIDA = "Código de moneda inválido";
    static final String MONEDA_NO_ADMITIDA = "El servicio de tasas no admite esa moneda";
    static final String SERVICIO_NO_DISPONIBLE =
            "El servicio de tasas de cambio no está disponible. Inténtelo más tarde";

    private static final Logger LOG = Logger.getLogger(ConversionService.class.getName());
    private static final Pattern CODIGO = Pattern.compile("[A-Z]{3}");

    private final ProveedorTasas proveedor;

    public ConversionService(ProveedorTasas proveedor) {
        this.proveedor = proveedor;
    }

    public Conversion convertir(BigDecimal importe, String origen, String destino) {
        if (importe == null || importe.signum() < 0) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, IMPORTE_INVALIDO);
        }
        if (origen == null || destino == null
                || !CODIGO.matcher(origen).matches() || !CODIGO.matcher(destino).matches()) {
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, MONEDA_INVALIDA);
        }
        if (origen.equals(destino)) {
            return new Conversion(importe, origen, destino, BigDecimal.ONE, null,
                    calcular(importe, BigDecimal.ONE));
        }
        try {
            TasaCambio tasa = proveedor.obtenerTasa(origen, destino);
            return new Conversion(importe, origen, destino, tasa.tasa(), tasa.fecha(),
                    calcular(importe, tasa.tasa()));
        } catch (ExcepcionProveedor e) {
            if (e.isMonedaNoAdmitida()) {
                throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.VALIDACION, MONEDA_NO_ADMITIDA);
            }
            LOG.log(Level.WARNING, "No se pudo consultar la tasa", e);
            throw new ExcepcionNegocio(ExcepcionNegocio.Tipo.SERVICIO_EXTERNO, SERVICIO_NO_DISPONIBLE);
        }
    }

    static BigDecimal calcular(BigDecimal importe, BigDecimal tasa) {
        return importe.multiply(tasa).setScale(2, RoundingMode.HALF_UP);
    }
}
