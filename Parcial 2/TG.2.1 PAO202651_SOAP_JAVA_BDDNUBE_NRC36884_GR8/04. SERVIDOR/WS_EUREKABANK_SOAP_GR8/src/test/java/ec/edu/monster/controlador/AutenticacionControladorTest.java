package ec.edu.monster.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import ec.edu.monster.dto.Resultado;
import ec.edu.monster.excepciones.CodigoError;
import ec.edu.monster.excepciones.ExcepcionMonster;
import ec.edu.monster.modelo.Empleado;
import ec.edu.monster.servicios.AutenticacionServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AutenticacionControladorTest {

    private static final Empleado EMPLEADO = new Empleado("0001", "Romero", "Castillo",
            "Carlos Alberto", "Trujillo", "Calle 1", "cromero");

    @Mock
    private AutenticacionServicio servicio;

    private AutenticacionControlador controlador;

    @BeforeEach
    void preparar() {
        controlador = new AutenticacionControlador(servicio);
    }

    @Test
    void unLoginValidoDelegaEnElServicioConLosValoresRecortados() throws Exception {
        when(servicio.login("cromero", "chicho")).thenReturn(EMPLEADO);

        Resultado<Empleado> resultado = controlador.login("  cromero ", " chicho  ");

        assertEquals(Resultado.Estado.OK, resultado.estado());
        assertEquals(EMPLEADO, resultado.datos());
    }

    @Test
    void unUsuarioVacioSeRechazaSinLlamarAlServicio() {
        Resultado<Empleado> resultado = controlador.login("   ", "chicho");

        assertEquals("DATA-001", resultado.codigo());
        assertEquals("El campo usuario es obligatorio", resultado.mensaje());
        verifyNoInteractions(servicio);
    }

    @Test
    void unaClaveMasLargaDeLoPermitidoSeRechazaSinLlamarAlServicio() {
        Resultado<Empleado> resultado = controlador.login("cromero", "1234567890123456");

        assertEquals("DATA-001", resultado.codigo());
        verifyNoInteractions(servicio);
    }

    @Test
    void lasCredencialesInvalidasDelServicioSeConvierteEnResultadoDeError() throws Exception {
        when(servicio.login("cromero", "mal")).thenThrow(new ExcepcionMonster(CodigoError.AUTH_001));

        Resultado<Empleado> resultado = controlador.login("cromero", "mal");

        assertEquals(Resultado.Estado.ERROR, resultado.estado());
        assertEquals("AUTH-001", resultado.codigo());
        verify(servicio).login("cromero", "mal");
    }
}
