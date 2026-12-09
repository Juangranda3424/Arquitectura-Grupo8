<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Consultar movimientos (barra lateral, ancho completo). Atributos de MovimientoControlador: «cuenta» (lo escrito),
     «invalido», «error», «sinMovimientos», «cuentaConsultada» y «tabla» (TablaMovimientos). --%>
<ui:pantalla titulo="${Textos.TITULO_MOVIMIENTOS}" modo="aplicacion" ancho="completo" activa="movimientos">
    <ui:formulario accion="/movimientos" ocupado="${Textos.CONSULTANDO}">
        <ui:encabezado><c:out value="${Textos.TITULO_MOVIMIENTOS}"/></ui:encabezado>
        <ui:campo-con-acciones>
            <jsp:attribute name="campo">
                <ui:campo id="cuenta" etiqueta="${Textos.CODIGO_CUENTA}" valor="${cuenta}" autofocus="true" invalido="${invalido == 'cuenta'}"/>
            </jsp:attribute>
            <jsp:attribute name="acciones">
                <ui:fila-botones>
                    <ui:boton icono="grafico">${Textos.CONSULTAR}</ui:boton>
                    <ui:boton tipo="secundario" href="/menu" cancelar="true" icono="equis">${Textos.CANCELAR}</ui:boton>
                </ui:fila-botones>
            </jsp:attribute>
        </ui:campo-con-acciones>
        <ui:mensaje mensaje="${error}"/>
        <ui:mensaje mensaje="${sinMovimientos}" tipo="exito"/>
    </ui:formulario>
    <c:if test="${not empty tabla}">
        <ui:tabla titulo="${Textos.movimientosDe(cuentaConsultada)}" cantidad="${Textos.cantidadMovimientos(tabla.filas.size())}"
                  columnas="${tabla.columnas}" alDerecha="${tabla.alDerecha}" filas="${tabla.filas}"/>
    </c:if>
</ui:pantalla>
