<%@ tag description="Estructura común de toda pantalla del cliente SOA. Modo «acceso»: pantalla dividida (panel de marca con degradado + tarjeta del formulario). Modo «aplicacion»: barra lateral, barra superior, contenido en tarjetas y pie. El tema inicial lo escribe el servidor y lo confirma un script en línea antes del primer pintado; recursos/js/tema.js lo cambia y lo recuerda." pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="titulo" required="true" description="Título de la pestaña (se completa con el nombre de la aplicación)." %>
<%@ attribute name="modo" required="false" description="acceso (dividida; por defecto) o aplicacion (barra lateral y tarjetas)." %>
<%@ attribute name="ancho" required="false" description="Solo en modo aplicacion: formulario (560; por defecto), amplio (880) o completo (1180)." %>
<%@ attribute name="activo" required="false" description="Sección resaltada en la barra lateral." %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="temaInicial" value="${initParam.tema == 'tema-claro' ? 'claro' : 'oscuro'}"/>
<!DOCTYPE html>
<html lang="es" data-tema="${temaInicial}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="color-scheme" content="light dark">
    <title><c:out value="${titulo}"/> · <c:out value="${initParam.nombreAplicacion}"/></title>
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
    <c:when test="${modo == 'aplicacion'}">
        <div class="marco">
            <ui:sidebar activo="${activo}"/>
            <div class="marco__principal">
                <ui:barra titulo="${titulo}"/>
                <main class="contenido contenido--${empty ancho ? 'formulario' : ancho}">
                    <div class="columna">
                        <jsp:doBody/>
                    </div>
                </main>
                <ui:pie/>
            </div>
        </div>
        <button type="button" class="velo" data-menu-cerrar aria-label="Cerrar menú" tabindex="-1"></button>
    </c:when>
    <c:otherwise>
        <div class="acceso">
            <aside class="acceso__marca">
                <ui:marca/>
                <div>
                    <p class="acceso__lema">Tu banco, con la agilidad de una fintech.</p>
                    <ul class="acceso__lista">
                        <li><ui:icono nombre="shield-check"/>Acceso seguro con las credenciales del servidor SOA</li>
                        <li><ui:icono nombre="wallet"/>Depósitos, retiros y transferencias entre cuentas</li>
                        <li><ui:icono nombre="qr-code"/>Mashup con pagos por QR, conversión y agencias</li>
                    </ul>
                </div>
                <p class="acceso__pie">
                    Grupo 8 · Arquitectura de Software<br>
                    Kevin Asmal · Josué Guallichico · Juan Granda
                </p>
            </aside>
            <main class="acceso__panel">
                <div class="acceso__tarjeta">
                    <div class="acceso__marca-corta"><ui:marca/></div>
                    <div class="columna">
                        <jsp:doBody/>
                    </div>
                </div>
            </main>
        </div>
    </c:otherwise>
</c:choose>

<script src="${base}/recursos/js/tema.js"></script>
<script src="${base}/recursos/js/app.js"></script>
</body>
</html>
