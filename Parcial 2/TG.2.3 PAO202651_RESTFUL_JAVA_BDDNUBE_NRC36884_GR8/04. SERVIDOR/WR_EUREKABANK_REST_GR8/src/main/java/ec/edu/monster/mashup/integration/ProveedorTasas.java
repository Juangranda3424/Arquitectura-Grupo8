package ec.edu.monster.mashup.integration;

import ec.edu.monster.mashup.model.TasaCambio;

/** Permite cambiar de proveedor de tasas sin tocar el resto de la aplicación. */
public interface ProveedorTasas {

    /**
     * @param base    código ISO de tres letras en mayúsculas
     * @param destino código ISO de tres letras en mayúsculas
     * @throws ExcepcionProveedor si la moneda no se admite o el servicio no responde
     */
    TasaCambio obtenerTasa(String base, String destino);
}
