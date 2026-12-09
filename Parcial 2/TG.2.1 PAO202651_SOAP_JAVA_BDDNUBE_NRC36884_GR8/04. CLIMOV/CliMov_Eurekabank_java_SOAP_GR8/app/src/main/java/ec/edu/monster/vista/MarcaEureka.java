package ec.edu.monster.vista;

import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.material.navigation.NavigationView;

import ec.edu.monster.R;

/**
 * Marca del Grupo 8 en la interfaz (S8): «EurekaBank», el subtítulo «Grupo 8 · Arquitectura de Software» y los
 * integrantes. Un solo lugar para no repetir los textos en cada pantalla; el logo vectorial va en los layouts.
 */
public final class MarcaEureka {

    private MarcaEureka() {
    }

    /** Nombre y subtítulo de la barra superior (o del panel de acceso). */
    public static void textos(TextView marca, TextView subtitulo) {
        if (marca != null) {
            marca.setText(Textos.NOMBRE_APLICACION);
        }
        if (subtitulo != null) {
            subtitulo.setText(Textos.SUBTITULO_GRUPO);
        }
    }

    /** Deja el interruptor de tema claro/oscuro listo para usar. */
    public static void tema(ImageButton boton) {
        TemaApp.instalar(boton);
    }

    /** Cabecera del panel de navegación lateral: marca, grupo e integrantes. */
    public static void cabeceraLateral(NavigationView navegacion) {
        if (navegacion == null) {
            return;
        }
        View cabecera = navegacion.getHeaderView(0);
        if (cabecera == null) {
            return;
        }
        textos(cabecera.findViewById(R.id.txtMarcaCabecera), cabecera.findViewById(R.id.txtSubtituloCabecera));
        TextView integrantes = cabecera.findViewById(R.id.txtIntegrantesCabecera);
        if (integrantes != null) {
            integrantes.setText(Textos.INTEGRANTES);
        }
    }
}
