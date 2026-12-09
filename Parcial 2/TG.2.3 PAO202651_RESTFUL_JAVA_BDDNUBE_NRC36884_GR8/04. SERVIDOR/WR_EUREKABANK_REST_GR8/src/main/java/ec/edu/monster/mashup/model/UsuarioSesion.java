package ec.edu.monster.mashup.model;

import java.io.Serializable;

/** Datos del usuario autenticado que se guardan en la sesión (sin credenciales). */
public record UsuarioSesion(Long clienteId, String nombre, String rol) implements Serializable {

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_CLIENTE = "CLIENTE";

    public boolean isAdmin() {
        return ROL_ADMIN.equals(rol);
    }

    // Los getters permiten leer el registro desde EL: ${usuario.nombre}
    public String getNombre() {
        return nombre;
    }

    public boolean getAdmin() {
        return isAdmin();
    }
}
