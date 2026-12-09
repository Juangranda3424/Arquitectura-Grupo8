<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="icono" required="false" description="símbolo de recursos/img/iconos.svg para el título" %>
<%@ attribute name="ancho" required="false" description="formulario (560; por defecto), amplio (880), completo (1180) o mapa (1200)" %>
<%@ attribute name="modo" required="false" description="acceso o aplicacion (por defecto)" %>
<%@ attribute name="activo" required="false" description="módulo resaltado en la barra lateral" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<%@ taglib prefix="comun" tagdir="/WEB-INF/tags" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="temaInicial" value="${empty initParam.tema or initParam.tema == 'tema-oscuro' ? 'oscuro' : 'claro'}"/>
<!DOCTYPE html>
<html lang="es" data-tema="${temaInicial}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title><c:out value="${titulo}"/> · EurekaBank Mashup</title>
    <%-- Tema antes del primer pintado: lo elegido por el usuario y, si no eligió, la preferencia del sistema --%>
    <script>
        (function () {
            try {
                var guardado = localStorage.getItem('eurekabank-tema');
                var prefiereClaro = window.matchMedia && window.matchMedia('(prefers-color-scheme: light)').matches;
                document.documentElement.setAttribute('data-tema', guardado || (prefiereClaro ? 'claro' : 'oscuro'));
            } catch (e) {
                /* sin localStorage se queda el tema que escribió el servidor */
            }
        })();
    </script>
    <link rel="stylesheet" href="${base}/recursos/css/estilos.css">
</head>
<body>
<%-- Degradado de la marca, declarado una sola vez por página (lo usa el monograma «E» de logo.tag) --%>
<svg class="degradados" aria-hidden="true" focusable="false" width="0" height="0" style="position:absolute">
    <defs>
        <linearGradient id="grad-marca" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stop-color="#4F46E5"/>
            <stop offset="1" stop-color="#7C3AED"/>
        </linearGradient>
    </defs>
</svg>

<c:choose>
    <c:when test="${modo == 'acceso'}">
        <div class="acceso">
            <aside class="acceso__marca">
                <comun:marca/>
                <div>
                    <p class="acceso__lema">Pague con QR, convierta saldos y ubique su agencia.</p>
                    <ul class="acceso__lista">
                        <li><ui:icono nombre="wallet"/>Cuentas y movimientos en un solo panel</li>
                        <li><ui:icono nombre="qr-code"/>Pagos en establecimientos con código QR</li>
                        <li><ui:icono nombre="map-pin"/>Agencias y rutas sobre el mapa</li>
                    </ul>
                </div>
                <p class="acceso__pie">
                    Grupo 8 · Arquitectura de Software<br>
                    Kevin Asmal · Josué Guallichico · Juan Granda
                </p>
            </aside>
            <main class="acceso__panel">
                <div class="acceso__tarjeta">
                    <div class="acceso__marca-corta"><comun:marca/></div>
                    <div class="columna">
                        <jsp:doBody/>
                    </div>
                </div>
            </main>
        </div>
    </c:when>
    <c:otherwise>
        <div class="marco">
            <ui:navegacion activo="${activo}"/>
            <div class="marco__principal">
                <ui:barra titulo="${titulo}" icono="${icono}"/>
                <main class="contenido contenido--${empty ancho ? 'formulario' : ancho}">
                    <div class="columna">
                        <h1 class="encabezado encabezado--pagina">
                            <c:if test="${not empty icono}"><ui:icono nombre="${icono}"/></c:if>
                            <c:out value="${titulo}"/>
                        </h1>
                        <jsp:doBody/>
                    </div>
                </main>
                <comun:pie/>
            </div>
        </div>
        <button type="button" class="velo" data-menu-cerrar aria-label="Cerrar menú" tabindex="-1"></button>
    </c:otherwise>
</c:choose>

<script src="${base}/recursos/js/tema.js"></script>
<script src="${base}/recursos/mashup/js/app.js"></script>
</body>
</html>
