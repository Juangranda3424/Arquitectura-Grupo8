<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Menú principal (ancho amplio, con barra lateral). Atributos que entrega MenuControlador: «nombre» y «paterno».
     Cada operación es una tarjeta KPI con degradado; el enlace es el mismo de siempre. --%>
<ui:pantalla titulo="${Textos.TITULO_MENU}" modo="aplicacion" ancho="amplio" activo="inicio">
    <div>
        <ui:encabezado plano="true"><c:out value="${Textos.saludo(nombre, paterno)}"/></ui:encabezado>
        <p class="subtitulo">¿Qué desea hacer hoy? Elija una operación para comenzar.</p>
    </div>

    <nav class="kpis" aria-label="Operaciones disponibles">
        <a class="kpi" href="${pageContext.request.contextPath}/deposito">
            <ui:icono nombre="circle-plus"/>
            <span class="kpi__titulo"><c:out value="${Textos.OPCION_DEPOSITO}"/></span>
            <span class="kpi__texto">Abone dinero a una cuenta del banco.</span>
        </a>
        <a class="kpi" href="${pageContext.request.contextPath}/retiro">
            <ui:icono nombre="circle-minus"/>
            <span class="kpi__titulo"><c:out value="${Textos.OPCION_RETIRO}"/></span>
            <span class="kpi__texto">Retire efectivo del saldo de una cuenta.</span>
        </a>
        <a class="kpi" href="${pageContext.request.contextPath}/transferencia">
            <ui:icono nombre="send"/>
            <span class="kpi__titulo"><c:out value="${Textos.OPCION_TRANSFERENCIA}"/></span>
            <span class="kpi__texto">Mueva un importe entre dos cuentas.</span>
        </a>
        <a class="kpi" href="${pageContext.request.contextPath}/movimientos">
            <ui:icono nombre="list"/>
            <span class="kpi__titulo"><c:out value="${Textos.OPCION_MOVIMIENTOS}"/></span>
            <span class="kpi__texto">Revise el historial de una cuenta.</span>
        </a>
    </nav>

    <ui:cerrar-sesion/>
</ui:pantalla>
