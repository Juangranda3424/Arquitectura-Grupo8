<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Panel principal" icono="layout-dashboard" ancho="completo" activo="panel">
    <section class="saldo">
        Bienvenido de nuevo
        <strong><c:out value="${sessionScope.mashupUsuario.nombre}"/></strong>
        <span>
            <c:choose>
                <c:when test="${sessionScope.mashupUsuario.admin}">Rol: administrador de comercios</c:when>
                <c:otherwise>Rol: cliente</c:otherwise>
            </c:choose>
        </span>
    </section>

    <h2 class="titulo-seccion">Servicios disponibles</h2>
    <nav class="cuadricula" aria-label="Servicios disponibles">
        <c:forEach var="opcion" items="${opciones}">
            <a class="opcion" href="${pageContext.request.contextPath}${opcion.ruta}">
                <ui:icono nombre="${opcion.icono}"/>
                <span><c:out value="${opcion.titulo}"/></span>
                <small><c:out value="${opcion.descripcion}"/></small>
            </a>
        </c:forEach>
    </nav>
</ui:pantalla>
