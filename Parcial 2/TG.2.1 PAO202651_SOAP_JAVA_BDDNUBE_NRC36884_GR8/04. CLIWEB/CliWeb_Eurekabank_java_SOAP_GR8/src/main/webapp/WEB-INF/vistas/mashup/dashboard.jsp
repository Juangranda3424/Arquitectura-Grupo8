<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<ui:pantalla titulo="Panel principal" icono="layout-dashboard">
    <p>Bienvenido, <c:out value="${sessionScope.mashupUsuario.nombre}"/>
        <c:if test="${sessionScope.mashupUsuario.admin}">(administrador)</c:if>.</p>
    <nav class="cuadricula" aria-label="Servicios disponibles">
        <c:forEach var="opcion" items="${opciones}">
            <a class="boton boton--primario opcion" href="${pageContext.request.contextPath}${opcion.ruta}">
                <ui:icono nombre="${opcion.icono}"/>
                <span><c:out value="${opcion.titulo}"/></span>
                <small><c:out value="${opcion.descripcion}"/></small>
            </a>
        </c:forEach>
    </nav>
</ui:pantalla>
