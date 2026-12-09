<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="icono" required="false" description="símbolo de img/iconos.svg para el título" %>
<%@ attribute name="ancho" required="false" description="completo (tablas) o mapa" %>
<%@ attribute name="modo" required="false" description="acceso o aplicacion (por defecto)" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${titulo}"/> - EurekaBank Mashup</title>
    <link rel="stylesheet" href="${base}/recursos/mashup/css/estilos.css">
</head>
<body class="tema-claro">
<c:choose>
    <c:when test="${modo == 'acceso'}">
        <main class="acceso">
            <div class="columna">
                <jsp:doBody/>
            </div>
        </main>
    </c:when>
    <c:otherwise>
        <header class="barra">
            <a class="barra__marca" href="${base}/mashup/dashboard"><ui:icono nombre="landmark"/>EurekaBank Mashup</a>
            <c:if test="${not empty sessionScope.mashupUsuario}">
                <span class="barra__usuario"><c:out value="${sessionScope.mashupUsuario.nombre}"/></span>
                <form method="post" action="${base}/mashup/logout">
                    <ui:csrf/>
                    <button type="submit" class="boton boton--secundario"><ui:icono nombre="log-out"/>Cerrar sesión</button>
                </form>
            </c:if>
        </header>
        <main class="contenido ${empty ancho ? '' : 'contenido--'}${ancho}">
            <h1 class="encabezado">
                <c:if test="${not empty icono}"><ui:icono nombre="${icono}"/></c:if>
                <c:out value="${titulo}"/>
            </h1>
            <jsp:doBody/>
        </main>
    </c:otherwise>
</c:choose>
<script src="${base}/recursos/mashup/js/app.js"></script>
</body>
</html>
