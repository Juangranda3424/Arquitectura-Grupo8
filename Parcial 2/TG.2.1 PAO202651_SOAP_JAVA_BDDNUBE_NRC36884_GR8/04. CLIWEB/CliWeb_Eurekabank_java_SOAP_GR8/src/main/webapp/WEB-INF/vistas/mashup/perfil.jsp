<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<ui:pantalla titulo="Mi perfil" icono="user" activo="perfil">
    <dl class="panel datos">
        <dt>Nombre</dt>
        <dd><c:out value="${perfil.nombreCompleto}"/></dd>
        <dt>Identificación</dt>
        <dd><c:out value="${perfil.identificacion}"/></dd>
        <dt>Correo</dt>
        <dd><c:out value="${perfil.correo}"/></dd>
        <dt>Teléfono</dt>
        <dd><c:out value="${empty perfil.telefono ? 'No registrado' : perfil.telefono}"/></dd>
    </dl>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${pageContext.request.contextPath}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
