<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<%-- Atributos que entrega ContextoMashup.mostrarError: «estadoError» (HTTP) y «detalleError» (mensaje, si lo hay). --%>
<c:choose>
    <c:when test="${not empty detalleError}">
        <c:set var="detalle" value="${detalleError}"/>
    </c:when>
    <c:when test="${estadoError == 403}">
        <c:set var="detalle" value="No tiene permiso para realizar esta acción."/>
    </c:when>
    <c:when test="${estadoError == 404}">
        <c:set var="detalle" value="La página solicitada no existe."/>
    </c:when>
    <c:otherwise>
        <c:set var="detalle" value="No fue posible procesar la solicitud. Inténtelo más tarde."/>
    </c:otherwise>
</c:choose>
<ui:pantalla titulo="No se pudo completar" icono="triangle-alert">
    <ui:mensaje texto="${detalle}"/>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${pageContext.request.contextPath}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
