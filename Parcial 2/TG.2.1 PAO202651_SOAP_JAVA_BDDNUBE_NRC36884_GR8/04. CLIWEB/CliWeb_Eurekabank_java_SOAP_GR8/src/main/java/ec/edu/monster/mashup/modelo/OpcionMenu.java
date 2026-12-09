package ec.edu.monster.mashup.modelo;

/** Acceso a un módulo desde el panel principal. */
public class OpcionMenu {

    private final String titulo;
    private final String descripcion;
    private final String ruta;
    private final String icono;

    /** @param icono nombre de un símbolo de recursos/img/iconos.svg */
    public OpcionMenu(String titulo, String descripcion, String ruta, String icono) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ruta = ruta;
        this.icono = icono;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getRuta() {
        return ruta;
    }

    public String getIcono() {
        return icono;
    }
}
