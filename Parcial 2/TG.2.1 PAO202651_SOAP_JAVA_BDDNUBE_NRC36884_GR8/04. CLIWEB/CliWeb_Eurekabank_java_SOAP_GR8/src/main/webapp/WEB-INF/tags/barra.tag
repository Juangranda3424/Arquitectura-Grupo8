<%@ tag description="Barra superior de las pantallas del cliente SOA: abre el menú en pantallas estrechas, muestra el título de la pantalla, el cambio de tema y el empleado de la sesión (lo deja ContextoWeb.mostrar)." pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="titulo" required="true" description="Título de la pantalla en curso." %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="inicial" value="${fn:toUpperCase(fn:substring(empleadoNombre, 0, 1))}"/>
<header class="barra-superior">
    <button type="button" class="boton-icono" data-menu-toggle aria-label="Abrir menú" title="Abrir menú">
        <ui:icono nombre="menu"/>
    </button>
    <p class="barra-superior__titulo"><c:out value="${titulo}"/></p>
    <ui:tema/>
    <c:if test="${not empty empleadoNombre}">
        <span class="usuario" title="<c:out value='${empleadoNombre} ${empleadoPaterno}'/>">
            <span class="usuario__iniciales" aria-hidden="true"><c:out value="${empty inicial ? 'EB' : inicial}"/></span>
            <span class="usuario__texto"><c:out value="${empleadoNombre} ${empleadoPaterno}"/></span>
        </span>
    </c:if>
</header>
