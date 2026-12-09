<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Menú principal (barra lateral, ancho amplio). Atributos que entrega MenuControlador: «nombre» y «paterno». --%>
<ui:pantalla titulo="${Textos.TITULO_MENU}" modo="aplicacion" ancho="amplio" activa="menu" usuario="${nombre} ${paterno}">
    <div class="heroe">
        <span class="heroe__etiqueta">EurekaBank · Grupo 8</span>
        <ui:encabezado plano="true"><c:out value="${Textos.saludo(nombre, paterno)}"/></ui:encabezado>
        <p class="heroe__texto">Elija la operación que desea realizar. Cada movimiento queda registrado en la cuenta.</p>
    </div>
    <ui:cuadricula-acciones>
        <ui:boton href="/deposito" ancho="true" icono="deposito">${Textos.OPCION_DEPOSITO}</ui:boton>
        <ui:boton href="/retiro" ancho="true" icono="retiro">${Textos.OPCION_RETIRO}</ui:boton>
        <ui:boton href="/transferencia" ancho="true" icono="transferencia">${Textos.OPCION_TRANSFERENCIA}</ui:boton>
        <ui:boton href="/movimientos" ancho="true" icono="movimientos">${Textos.OPCION_MOVIMIENTOS}</ui:boton>
    </ui:cuadricula-acciones>
    <ui:cerrar-sesion/>
</ui:pantalla>
