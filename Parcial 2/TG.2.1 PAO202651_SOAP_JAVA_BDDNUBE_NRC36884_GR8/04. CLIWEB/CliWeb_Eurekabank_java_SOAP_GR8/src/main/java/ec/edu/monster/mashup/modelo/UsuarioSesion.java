package ec.edu.monster.mashup.modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 * Datos del usuario autenticado del Mashup que se guardan en la sesión (sin credenciales). Es una clase y no un
 * {@code record}: las vistas leen {@code ${mashupUsuario.admin}}, que no es un componente, y el resolutor de EL de
 * algunos contenedores trata los {@code record} solo por sus componentes.
 */
public final class UsuarioSesion implements Serializable {

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_CLIENTE = "CLIENTE";

    private static final long serialVersionUID = 1L;

    private final Long clienteId;
    private final String nombre;
    private final String rol;

    public UsuarioSesion(Long clienteId, String nombre, String rol) {
        this.clienteId = clienteId;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Long clienteId() {
        return clienteId;
    }

    public String nombre() {
        return nombre;
    }

    public String rol() {
        return rol;
    }

    public boolean isAdmin() {
        return ROL_ADMIN.equals(rol);
    }

    // Lectura desde EL: ${mashupUsuario.nombre}, ${mashupUsuario.admin}
    public Long getClienteId() {
        return clienteId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public boolean getAdmin() {
        return isAdmin();
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof UsuarioSesion u && Objects.equals(clienteId, u.clienteId)
                && Objects.equals(nombre, u.nombre) && Objects.equals(rol, u.rol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(clienteId, nombre, rol);
    }

    @Override
    public String toString() {
        return "UsuarioSesion[clienteId=" + clienteId + ", nombre=" + nombre + ", rol=" + rol + "]";
    }
}
