<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="titulo" required="true" description="Título de la página en curso." %>
<%@ attribute name="icono" required="false" description="símbolo de recursos/img/iconos.svg para el título" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<%@ taglib prefix="comun" tagdir="/WEB-INF/tags" %>
<c:set var="inicial" value="${fn:toUpperCase(fn:substring(sessionScope.mashupUsuario.nombre, 0, 1))}"/>
<header class="barra-superior">
    <button type="button" class="boton-icono" data-menu-toggle aria-label="Abrir menú" title="Abrir menú">
        <ui:icono nombre="menu"/>
    </button>
    <p class="barra-superior__titulo">
        <c:if test="${not empty icono}"><ui:icono nombre="${icono}"/></c:if>
        <c:out value="${titulo}"/>
    </p>
    <comun:tema/>
    <c:if test="${not empty sessionScope.mashupUsuario}">
        <span class="usuario" title="<c:out value='${sessionScope.mashupUsuario.nombre}'/>">
            <span class="usuario__iniciales" aria-hidden="true"><c:out value="${empty inicial ? 'EB' : inicial}"/></span>
            <span class="usuario__texto"><c:out value="${sessionScope.mashupUsuario.nombre}"/></span>
        </span>
    </c:if>
</header>
