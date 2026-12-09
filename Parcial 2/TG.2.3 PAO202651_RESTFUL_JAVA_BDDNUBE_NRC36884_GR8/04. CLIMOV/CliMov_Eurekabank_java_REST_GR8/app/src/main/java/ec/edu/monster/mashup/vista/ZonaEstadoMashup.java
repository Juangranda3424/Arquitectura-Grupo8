package ec.edu.monster.mashup.vista;

import android.view.View;

import ec.edu.monster.R;
import ec.edu.monster.databinding.MashupZonaEstadoBinding;

/**
 * Zona de estado del Mashup (tema claro): un solo lugar que muestra, de una en una, el indicador de ocupado con su
 * texto, un error o un éxito; oculto cuando no hay nada que mostrar. Solo dibuja lo que el estado del controlador dice.
 */
final class ZonaEstadoMashup {

    private final MashupZonaEstadoBinding binding;

    ZonaEstadoMashup(MashupZonaEstadoBinding binding) {
        this.binding = binding;
    }

    /**
     * @param ocupado si hay una llamada en curso: {@code mensaje} es entonces el texto del indicador
     * @param mensaje texto del error o del éxito, o {@code null} si no hay nada que mostrar
     * @param error   si {@code mensaje} es un error (barra roja) o un éxito (barra verde)
     */
    void mostrar(boolean ocupado, String mensaje, boolean error) {
        binding.progreso.setVisibility(ocupado ? View.VISIBLE : View.GONE);
        binding.txtOcupado.setVisibility(ocupado ? View.VISIBLE : View.GONE);
        binding.txtOcupado.setText(ocupado ? mensaje : null);

        boolean hayMensaje = !ocupado && mensaje != null;
        binding.txtMensaje.setVisibility(hayMensaje ? View.VISIBLE : View.GONE);
        if (hayMensaje) {
            binding.txtMensaje.setBackgroundResource(error ? R.drawable.m_mensaje_error : R.drawable.m_mensaje_exito);
            binding.txtMensaje.setText(mensaje);
        } else {
            binding.txtMensaje.setText(null);
        }
    }
}
