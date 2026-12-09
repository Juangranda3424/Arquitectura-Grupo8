<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Menú principal (ancho completo, 640). Atributos que entrega MenuControlador: «nombre» y «paterno» del empleado. --%>
<ui:pantalla titulo="${Textos.TITULO_MENU}" modo="aplicacion" ancho="amplio">
    <ui:encabezado plano="true"><c:out value="${Textos.saludo(nombre, paterno)}"/></ui:encabezado>
    <ui:cuadricula-acciones>
        <ui:boton href="/deposito" ancho="true">${Textos.OPCION_DEPOSITO}</ui:boton>
        <ui:boton href="/retiro" ancho="true">${Textos.OPCION_RETIRO}</ui:boton>
        <ui:boton href="/transferencia" ancho="true">${Textos.OPCION_TRANSFERENCIA}</ui:boton>
        <ui:boton href="/movimientos" ancho="true">${Textos.OPCION_MOVIMIENTOS}</ui:boton>
    </ui:cuadricula-acciones>
    <ui:cerrar-sesion/>
</ui:pantalla>
