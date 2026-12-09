package ec.edu.monster.mashup.modelo;

import java.math.BigDecimal;

/** Datos de una agencia para el mapa. */
public final class AgenciaMapa {

    private final Long id;
    private final String codigo;
    private final String nombre;
    private final String direccion;
    private final String ciudad;
    private final String provincia;
    private final String telefono;
    private final String horario;
    private final String servicios;
    private final BigDecimal latitud;
    private final BigDecimal longitud;

    public AgenciaMapa(Long id, String codigo, String nombre, String direccion, String ciudad, String provincia,
            String telefono, String horario, String servicios, BigDecimal latitud, BigDecimal longitud) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.provincia = provincia;
        this.telefono = telefono;
        this.horario = horario;
        this.servicios = servicios;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public String getProvincia() { return provincia; }
    public String getTelefono() { return telefono; }
    public String getHorario() { return horario; }
    public String getServicios() { return servicios; }
    public BigDecimal getLatitud() { return latitud; }
    public BigDecimal getLongitud() { return longitud; }
}
