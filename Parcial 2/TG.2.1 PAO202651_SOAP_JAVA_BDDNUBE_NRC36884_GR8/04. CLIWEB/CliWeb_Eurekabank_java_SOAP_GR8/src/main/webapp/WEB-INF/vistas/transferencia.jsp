<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Transferencia (ancho amplio). Atributos de TransferenciaControlador: «accion»; y los que deja el POST anterior: «error»,
     «exito», «invalido», «origen», «destino», «importe», «tarjetaOrigen» y «tarjetaDestino» (DatosMovimiento). --%>
<ui:pantalla titulo="${Textos.TITULO_TRANSFERENCIA}" modo="aplicacion" ancho="amplio" activo="transferencia">
    <ui:formulario accion="${accion}" ocupado="${Textos.PROCESANDO}">
        <ui:encabezado><c:out value="${Textos.TITULO_TRANSFERENCIA}"/></ui:encabezado>
        <p class="subtitulo">Indique la cuenta de origen, la de destino y el importe.</p>
        <ui:fila-campos>
            <jsp:attribute name="izquierda">
                <ui:campo id="origen" etiqueta="${Textos.CUENTA_ORIGEN}" valor="${origen}"
                          autofocus="${invalido != 'destino' && invalido != 'importe'}" invalido="${invalido == 'origen'}"/>
            </jsp:attribute>
            <jsp:attribute name="derecha">
                <ui:campo id="destino" etiqueta="${Textos.CUENTA_DESTINO}" valor="${destino}"
                          autofocus="${invalido == 'destino'}" invalido="${invalido == 'destino'}"/>
            </jsp:attribute>
        </ui:fila-campos>
        <ui:campo id="importe" etiqueta="${Textos.IMPORTE}" valor="${importe}" inputmode="decimal" centrado="true"
                  autofocus="${invalido == 'importe'}" invalido="${invalido == 'importe'}"/>
        <ui:fila-botones>
            <ui:boton>${Textos.TRANSFERIR}</ui:boton>
            <ui:boton tipo="secundario" href="/menu" cancelar="true">${Textos.CANCELAR}</ui:boton>
        </ui:fila-botones>
        <ui:mensaje mensaje="${error}"/>
        <ui:mensaje mensaje="${exito}" tipo="exito"/>
    </ui:formulario>
    <c:if test="${not empty tarjetaOrigen}">
        <ui:tarjetas>
            <ui:tarjeta titulo="${tarjetaOrigen.estado}" suma="${tarjetaOrigen.suma}"
                        monto="${Formato.monedaConSigno(tarjetaOrigen.importe, tarjetaOrigen.suma)}"
                        variacion="${Formato.moneda(tarjetaOrigen.saldoAnterior)} → ${Formato.moneda(tarjetaOrigen.saldoNuevo)}"
                        pie="${Textos.pieMovimiento(tarjetaOrigen.cuenta, tarjetaOrigen.numeroMovimiento)}"/>
            <ui:tarjeta titulo="${tarjetaDestino.estado}" suma="${tarjetaDestino.suma}"
                        monto="${Formato.monedaConSigno(tarjetaDestino.importe, tarjetaDestino.suma)}"
                        variacion="${Formato.moneda(tarjetaDestino.saldoAnterior)} → ${Formato.moneda(tarjetaDestino.saldoNuevo)}"
                        pie="${Textos.pieMovimiento(tarjetaDestino.cuenta, tarjetaDestino.numeroMovimiento)}"/>
        </ui:tarjetas>
    </c:if>
</ui:pantalla>
