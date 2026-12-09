package ec.edu.monster.vista;

/**
 * Pantallas que la ventana principal muestra. El acceso usa la disposición dividida; las demás, el ancho completo
 * sobre la imagen de fondo (docs/PANTALLAS.md §1). {@code anchoCompleto}: el contenido ocupa todo el ancho en lugar
 * de una columna centrada.
 */
public enum Pantalla {
    LOGIN(true, false),
    MENU(false, false),
    DEPOSITO(false, false),
    RETIRO(false, false),
    TRANSFERENCIA(false, false),
    MOVIMIENTOS(false, true);

    private final boolean acceso;
    private final boolean anchoCompleto;

    Pantalla(boolean acceso, boolean anchoCompleto) {
        this.acceso = acceso;
        this.anchoCompleto = anchoCompleto;
    }

    public boolean esAcceso() {
        return acceso;
    }

    public boolean esAnchoCompleto() {
        return anchoCompleto;
    }
}
