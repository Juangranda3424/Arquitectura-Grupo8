package ec.edu.monster.vista;

/**
 * Pantallas que la ventana principal muestra. El acceso usa la disposición dividida (marca + formulario); las demás se
 * muestran dentro del chasis, con la barra lateral y la cabecera. {@code anchoCompleto}: el contenido ocupa todo el
 * ancho disponible en lugar de una columna centrada.
 */
public enum Pantalla {
    LOGIN(true, false, Textos.TITULO_LOGIN, Textos.SUBTITULO_LOGIN),
    MENU(false, false, Textos.TITULO_MENU, Textos.SUBTITULO_PANEL),
    DEPOSITO(false, false, Textos.TITULO_DEPOSITO, Textos.SUBTITULO_DEPOSITO),
    RETIRO(false, false, Textos.TITULO_RETIRO, Textos.SUBTITULO_RETIRO),
    TRANSFERENCIA(false, false, Textos.TITULO_TRANSFERENCIA, Textos.SUBTITULO_TRANSFERENCIA),
    MOVIMIENTOS(false, true, Textos.TITULO_MOVIMIENTOS, Textos.SUBTITULO_MOVIMIENTOS);

    private final boolean acceso;
    private final boolean anchoCompleto;
    private final String titulo;
    private final String subtitulo;

    Pantalla(boolean acceso, boolean anchoCompleto, String titulo, String subtitulo) {
        this.acceso = acceso;
        this.anchoCompleto = anchoCompleto;
        this.titulo = titulo;
        this.subtitulo = subtitulo;
    }

    public boolean esAcceso() {
        return acceso;
    }

    public boolean esAnchoCompleto() {
        return anchoCompleto;
    }

    /** Título que la cabecera muestra para esta pantalla. */
    public String getTitulo() {
        return titulo;
    }

    /** Línea de apoyo que la cabecera muestra bajo el título. */
    public String getSubtitulo() {
        return subtitulo;
    }

    /** Etiqueta de esta pantalla en la barra lateral. */
    public String getNavegacion() {
        return switch (this) {
            case MENU -> Textos.NAV_PANEL;
            case DEPOSITO -> Textos.OPCION_DEPOSITO;
            case RETIRO -> Textos.OPCION_RETIRO;
            case TRANSFERENCIA -> Textos.OPCION_TRANSFERENCIA;
            case MOVIMIENTOS -> Textos.OPCION_MOVIMIENTOS;
            case LOGIN -> Textos.TITULAR_ACCESO;
        };
    }
}
