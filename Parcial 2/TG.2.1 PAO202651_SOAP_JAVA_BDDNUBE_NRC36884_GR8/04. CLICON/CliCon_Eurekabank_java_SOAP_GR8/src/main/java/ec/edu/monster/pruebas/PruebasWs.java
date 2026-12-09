package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.Verificador.igual;
import static ec.edu.monster.pruebas.Verificador.lanza;
import static ec.edu.monster.pruebas.Verificador.verdadero;

import ec.edu.monster.excepciones.ExcepcionServicio;
import ec.edu.monster.ws.TraductorRed;
import jakarta.xml.ws.WebServiceException;

/**
 * Pruebas manuales de la capa {@code ws} (ejecutar con <i>Run File</i>). Cada una replica un método JUnit del mismo
 * nombre; el Javadoc indica de cuál.
 */
public class PruebasWs {

    public static void main(String[] args) {
        System.exit(ejecutar(1).resumen());
    }

    public static Verificador ejecutar(int primera) {
        Verificador v = new Verificador("Pruebas de ws", primera);
        PruebasWs p = new PruebasWs();

        v.ejecutar("unFalloDeRedSeTraduceACodigoRedConElMensajeGenericoYConservaLaCausa",
                p::unFalloDeRedSeTraduceACodigoRedConElMensajeGenericoYConservaLaCausa);
        v.ejecutar("unErrorDeProgramacionQueNoEsDeRedNoSeDisfrazaDeRed",
                p::unErrorDeProgramacionQueNoEsDeRedNoSeDisfrazaDeRed);
        return v;
    }

    /** Réplica de TraductorRedTest.unFalloDeRedSeTraduceACodigoRedConElMensajeGenericoYConservaLaCausa */
    private void unFalloDeRedSeTraduceACodigoRedConElMensajeGenericoYConservaLaCausa() {
        WebServiceException causa = new WebServiceException("Connection refused");

        ExcepcionServicio e = lanza(ExcepcionServicio.RED, () -> TraductorRed.llamar(() -> {
            throw causa;
        }));

        igual(ExcepcionServicio.MENSAJE_RED, e.getMessage());
        verdadero(e.getCause() == causa, "conserva la causa original");
        verdadero(e.servidorNoDisponible(), "se reconoce como servidor no disponible");
    }

    /** Réplica de TraductorRedTest.unErrorDeProgramacionQueNoEsDeRedNoSeDisfrazaDeRed */
    private void unErrorDeProgramacionQueNoEsDeRedNoSeDisfrazaDeRed() {
        lanza(IllegalStateException.class, () -> TraductorRed.llamar(() -> {
            throw new IllegalStateException("error de programación");
        }));
    }
}
