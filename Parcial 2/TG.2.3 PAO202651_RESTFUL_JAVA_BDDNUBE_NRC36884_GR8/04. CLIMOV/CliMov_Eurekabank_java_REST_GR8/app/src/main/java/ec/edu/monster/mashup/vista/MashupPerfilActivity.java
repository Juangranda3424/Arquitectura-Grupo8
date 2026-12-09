package ec.edu.monster.mashup.vista;

import android.os.Bundle;
import android.view.View;

import ec.edu.monster.databinding.ActivityMashupPerfilBinding;
import ec.edu.monster.mashup.controlador.PerfilMashupControlador;
import ec.edu.monster.mashup.modelo.PerfilCliente;

/** Mi perfil: nombre, identificación, correo y teléfono del cliente. Solo dibuja el estado del controlador. */
public class MashupPerfilActivity extends PantallaMashupActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PerfilMashupControlador controlador = controlador(PerfilMashupControlador.class);
        if (sinSesion(controlador.haySesion())) {
            return;
        }

        ActivityMashupPerfilBinding binding = ActivityMashupPerfilBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        instalarBarra(binding.barra);

        binding.txtEncabezado.setText(TextosMashup.TITULO_PERFIL);
        binding.lblNombre.setText(TextosMashup.NOMBRE);
        binding.lblIdentificacion.setText(TextosMashup.IDENTIFICACION);
        binding.lblCorreo.setText(TextosMashup.CORREO);
        binding.lblTelefono.setText(TextosMashup.TELEFONO);
        binding.btnVolver.setText(TextosMashup.VOLVER);
        binding.btnVolver.setOnClickListener(v -> finish());

        ZonaEstadoMashup zona = new ZonaEstadoMashup(binding.zonaEstado);
        controlador.getEstado().observe(this, estado -> {
            zona.mostrar(estado.ocupado, estado.mensaje, estado.error);
            if (estado.datos.sesionNoValida) {
                volverPorSesionNoValida(estado.mensaje);
                return;
            }
            PerfilCliente perfil = estado.datos.valor;
            binding.panelDatos.setVisibility(perfil == null ? View.GONE : View.VISIBLE);
            if (perfil != null) {
                binding.txtNombre.setText(perfil.getNombreCompleto());
                binding.txtIdentificacion.setText(perfil.getIdentificacion());
                binding.txtCorreo.setText(perfil.getCorreo());
                String telefono = perfil.getTelefono();
                binding.txtTelefono.setText(telefono == null || telefono.isEmpty()
                        ? TextosMashup.NO_REGISTRADO : telefono);
            }
        });
        controlador.cargar();
    }
}
