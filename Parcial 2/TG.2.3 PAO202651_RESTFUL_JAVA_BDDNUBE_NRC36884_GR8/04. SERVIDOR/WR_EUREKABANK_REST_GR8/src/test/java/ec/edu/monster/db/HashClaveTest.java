package ec.edu.monster.db;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class HashClaveTest {

    @Test
    void elHashEsSha1EnHexadecimalMinuscula() {
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", HashClave.calcular("abc"));
    }

    @Test
    void coincideConElValorQueGuardaMysqlConSha() {
        // SELECT SHA('chicho'), SHA('monster9') en MySQL
        assertEquals("1c0108a5c6cda33ab8dca984c29c7fe86b5ccbf9", HashClave.calcular("chicho"));
        assertEquals("ce545786ea39ba4527f8fd50b7957ead139dc125", HashClave.calcular("monster9"));
    }

    @Test
    void laClaveDistingueMayusculas() {
        assertNotEquals(HashClave.calcular("chicho"), HashClave.calcular("Chicho"));
    }
}
