package ec.edu.monster.ws.contrato;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

/**
 * Respuesta de la consulta de movimientos. La lista llega vacía, nunca ausente (R7),
 * cuando hay un error o la cuenta no tiene movimientos.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "RespuestaMovimientos", propOrder = {"movimientos"})
public class RespuestaMovimientos extends RespuestaBase {

    @XmlElementWrapper(name = "movimientos")
    @XmlElement(name = "movimiento")
    private List<MovimientoDetalle> movimientos = new ArrayList<>();

    public RespuestaMovimientos() {
    }

    public List<MovimientoDetalle> getMovimientos() {
        return movimientos;
    }
}
