package ec.edu.monster.vista;

import ec.edu.monster.vista.estilo.Icono;

/**
 * Pantallas que la ventana principal muestra. {@code acceso}: se muestra en la disposición de acceso (panel de marca +
 * formulario), sin barra lateral. {@code anchoCompleto}: el contenido ocupa todo el ancho en lugar de una columna
 * centrada. Cada pantalla trae su título, su descripción y el icono con que aparece en la barra lateral.
 */
public enum Pantalla {
    LOGIN(true, false, Textos.TITULO_LOGIN, Textos.SUBTITULO_GRUPO, Icono.Forma.USUARIO),
    MENU(false, false, Textos.TITULO_MENU, Textos.DESCRIPCION_MENU, Icono.Forma.PANEL),
    DEPOSITO(false, false, Textos.TITULO_DEPOSITO, Textos.AYUDA_DEPOSITO, Icono.Forma.DEPOSITO),
    RETIRO(false, false, Textos.TITULO_RETIRO, Textos.AYUDA_RETIRO, Icono.Forma.RETIRO),
    TRANSFERENCIA(false, false, Textos.TITULO_TRANSFERENCIA, Textos.AYUDA_TRANSFERENCIA, Icono.Forma.TRANSFERENCIA),
    MOVIMIENTOS(false, true, Textos.TITULO_MOVIMIENTOS, Textos.AYUDA_MOVIMIENTOS, Icono.Forma.LISTA);

    private final boolean acceso;
    private final boolean anchoCompleto;
    private final String titulo;
    private final String descripcion;
    private final Icono.Forma icono;

    Pantalla(boolean acceso, boolean anchoCompleto, String titulo, String descripcion, Icono.Forma icono) {
        this.acceso = acceso;
        this.anchoCompleto = anchoCompleto;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.icono = icono;
    }

    public boolean esAcceso() {
        return acceso;
    }

    public boolean esAnchoCompleto() {
        return anchoCompleto;
    }

    public String titulo() {
        return titulo;
    }

    public String descripcion() {
        return descripcion;
    }

    public Icono.Forma icono() {
        return icono;
    }
}
