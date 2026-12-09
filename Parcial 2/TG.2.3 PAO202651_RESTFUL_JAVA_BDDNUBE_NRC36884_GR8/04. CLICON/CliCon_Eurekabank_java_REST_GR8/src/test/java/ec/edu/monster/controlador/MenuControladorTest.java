package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.vista.MenuVista;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenuControladorTest {

    private final List<String> empleadosMostrados = new ArrayList<>();
    private int indiceElegido;
    private MenuControlador controlador;

    @BeforeEach
    void preparar() {
        MenuVista vista = new MenuVista() {
            @Override public int elegirOperacion(String empleado) {
                empleadosMostrados.add(empleado);
                return indiceElegido;
            }
        };
        Sesion sesion = new Sesion();
        sesion.iniciar("cromero", "chicho", "0001", "Carlos Alberto", "Romero", "Castillo");
        controlador = new MenuControlador(vista, sesion);
    }

    @Test
    void cadaIndiceDeLaVistaSeTraduceASuOperacion() {
        OpcionMenu[] esperadas = {OpcionMenu.DEPOSITO, OpcionMenu.RETIRO, OpcionMenu.TRANSFERENCIA,
                OpcionMenu.MOVIMIENTOS};
        for (int i = 0; i < esperadas.length; i++) {
            indiceElegido = i;
            assertEquals(esperadas[i], controlador.elegir());
        }
    }

    @Test
    void elCeroCierraSesionYLaVistaRecibeElSaludoConElNombreDeLaSesion() {
        indiceElegido = -1;

        assertEquals(OpcionMenu.CERRAR_SESION, controlador.elegir());
        assertEquals(List.of("¡Hola de nuevo Carlos Alberto Romero!"), empleadosMostrados);
    }
}
