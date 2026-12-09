package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.EstilosUi;
import ec.edu.monster.vista.estilo.TarjetaKpi;
import ec.edu.monster.vista.estilo.Tema;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Panel principal (S8): saludo · tres tarjetas KPI con degradado · cuadrícula 2 × 2 de operaciones · Cerrar sesión.
 * Las operaciones son tarjetas-acción: toda la tarjeta es el botón.
 */
public class MenuVista extends VistaBase {

    /** Operaciones del menú, en el orden de la cuadrícula. */
    public enum Opcion {
        DEPOSITO(Textos.OPCION_DEPOSITO, Textos.DESCRIPCION_DEPOSITO),
        RETIRO(Textos.OPCION_RETIRO, Textos.DESCRIPCION_RETIRO),
        TRANSFERENCIA(Textos.OPCION_TRANSFERENCIA, Textos.DESCRIPCION_TRANSFERENCIA),
        MOVIMIENTOS(Textos.OPCION_MOVIMIENTOS, Textos.DESCRIPCION_MOVIMIENTOS);

        private final String texto;
        private final String descripcion;

        Opcion(String texto, String descripcion) {
            this.texto = texto;
            this.descripcion = descripcion;
        }
    }

    private final JLabel saludo = new JLabel(" ");
    private final Map<Opcion, JButton> botones = new EnumMap<>(Opcion.class);
    private final JButton cerrarSesion = EstilosUi.botonSecundario(Textos.CERRAR_SESION);

    public MenuVista() {
        super(0);

        saludo.setFont(EstilosUi.fuente(Font.BOLD, Tema.TAM_TITULO_PANTALLA));
        saludo.setForeground(Tema.TEXTO);

        JPanel kpis = new JPanel(new GridLayout(1, 3, Tema.ESPACIO_BLOQUE, 0));
        kpis.setOpaque(false);
        kpis.add(new TarjetaKpi(Textos.KPI_SESION, Textos.KPI_SESION_VALOR, Textos.KPI_SESION_DETALLE));
        kpis.add(new TarjetaKpi(Textos.KPI_OPERACIONES, Textos.KPI_OPERACIONES_VALOR,
                Textos.KPI_OPERACIONES_DETALLE));
        kpis.add(new TarjetaKpi(Textos.KPI_CONEXION, Textos.KPI_CONEXION_VALOR, Textos.KPI_CONEXION_DETALLE));

        JPanel cuadricula = new JPanel(new GridLayout(2, 2, Tema.ESPACIO_BLOQUE, Tema.ESPACIO_BLOQUE));
        cuadricula.setOpaque(false);
        for (Opcion opcion : Opcion.values()) {
            JButton boton = EstilosUi.botonTarjeta(opcion.texto, opcion.descripcion);
            botones.put(opcion, boton);
            cuadricula.add(boton);
        }
        registrar(botones.values().toArray(new JButton[0]));
        registrar(cerrarSesion);

        add(izquierda(saludo));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(kpis));
        add(separacion(Tema.ESPACIO_SECCION));
        add(izquierda(EstilosUi.rotulo(Textos.ROTULO_OPERACIONES)));
        add(separacion(Tema.ESPACIO_BLOQUE / 2));
        add(izquierda(cuadricula));
        add(separacion(Tema.ESPACIO_ACCIONES_SALIDA));
        add(izquierda(filaBotones(cerrarSesion)));
    }

    /** Saludo permanente al empleado en sesión. */
    public void mostrarSaludo(String nombre, String paterno) {
        saludo.setText(Textos.saludo(nombre, paterno));
        revalidate();
    }

    public void alElegir(Consumer<Opcion> accion) {
        botones.forEach((opcion, boton) -> boton.addActionListener(e -> accion.accept(opcion)));
    }

    public void alCerrarSesion(Runnable accion) {
        cerrarSesion.addActionListener(e -> accion.run());
    }

    @Override
    public void alMostrar() {
        botones.get(Opcion.DEPOSITO).requestFocusInWindow();
    }
}
