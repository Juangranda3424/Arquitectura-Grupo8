<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Depósito y retiro. Atributos de CuentaControlador: «titulo», «boton», «accion»; y los que deja el POST anterior:
     «error», «invalido», «cuenta», «importe» y «tarjeta» (DatosMovimiento). --%>
<c:set var="activo" value="${accion == '/retiro' ? 'retiro' : 'deposito'}"/>
<ui:pantalla titulo="${titulo}" modo="aplicacion" activo="${activo}">
    <ui:formulario accion="${accion}" ocupado="${Textos.PROCESANDO}">
        <ui:encabezado><c:out value="${titulo}"/></ui:encabezado>
        <p class="subtitulo">Indique la cuenta y el importe de la operación.</p>
        <ui:campo id="cuenta" etiqueta="${Textos.CODIGO_CUENTA}" valor="${cuenta}"
                  autofocus="${invalido != 'importe'}" invalido="${invalido == 'cuenta'}"/>
        <ui:campo id="importe" etiqueta="${Textos.IMPORTE}" valor="${importe}" inputmode="decimal"
                  autofocus="${invalido == 'importe'}" invalido="${invalido == 'importe'}"/>
        <ui:fila-botones>
            <ui:boton><c:out value="${boton}"/></ui:boton>
            <ui:boton tipo="secundario" href="/menu" cancelar="true">${Textos.CANCELAR}</ui:boton>
        </ui:fila-botones>
        <ui:mensaje mensaje="${error}"/>
    </ui:formulario>
    <c:if test="${not empty tarjeta}">
        <ui:tarjetas>
            <ui:tarjeta titulo="${tarjeta.estado}" suma="${tarjeta.suma}"
                        monto="${Formato.monedaConSigno(tarjeta.importe, tarjeta.suma)}"
                        variacion="${Formato.moneda(tarjeta.saldoAnterior)} → ${Formato.moneda(tarjeta.saldoNuevo)}"
                        pie="${Textos.pieMovimiento(tarjeta.cuenta, tarjeta.numeroMovimiento)}"/>
        </ui:tarjetas>
    </c:if>
</ui:pantalla>
