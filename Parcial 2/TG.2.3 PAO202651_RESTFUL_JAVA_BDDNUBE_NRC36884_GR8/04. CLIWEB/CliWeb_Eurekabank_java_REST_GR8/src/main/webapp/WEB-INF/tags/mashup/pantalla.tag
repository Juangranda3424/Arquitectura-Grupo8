<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<%@ attribute name="titulo" required="true" %>
<%@ attribute name="icono" required="false" description="símbolo de img/iconos.svg para el título" %>
<%@ attribute name="ancho" required="false" description="completo (tablas) o mapa" %>
<%@ attribute name="modo" required="false" description="acceso o aplicacion (por defecto)" %>
<%@ attribute name="activa" required="false" description="módulo del menú lateral que corresponde a la pantalla: dashboard, cuentas, movimientos, conversion, pago-qr, historial, perfil, comercios o agencias" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="usuario" value="${sessionScope.mashupUsuario}"/>
<!DOCTYPE html>
<html lang="es" data-tema="${initParam.tema == 'tema-oscuro' ? 'oscuro' : 'claro'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${titulo}"/> · EurekaBank Mashup</title>
    <%-- Tema antes de pintar (evita el destello del tema equivocado). Lo alterna recursos/js/tema.js. --%>
    <script>
        (function () {
            var raiz = document.documentElement;
            var tema = raiz.getAttribute('data-tema');
            try {
                var guardado = window.localStorage.getItem('eurekabank-tema');
                if (guardado === 'claro' || guardado === 'oscuro') {
                    tema = guardado;
                } else if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
                    tema = 'oscuro';
                }
            } catch (e) {
                tema = tema === 'oscuro' ? 'oscuro' : 'claro';
            }
            raiz.setAttribute('data-tema', tema);
        })();
    </script>
    <link rel="stylesheet" href="${base}/recursos/mashup/css/estilos.css">
</head>
<body>
<c:choose>
    <c:when test="${modo == 'acceso'}">
        <div class="acceso">
            <section class="acceso__marca">
                <ui:marca lema="Mashup · Grupo 8 · Arquitectura de Software"/>
                <p class="acceso__titular">Pagos QR, cuentas y mapas en un solo lugar</p>
                <ul class="acceso__lista">
                    <li><ui:icono nombre="qr-code"/>Pago en establecimientos con código QR</li>
                    <li><ui:icono nombre="coins"/>Conversión de monedas con tasa externa</li>
                    <li><ui:icono nombre="map-pin"/>Agencias, rutas y perfil del cliente</li>
                </ul>
                <p class="acceso__equipo">Kevin Asmal · Josué Guallichico · Juan Granda</p>
            </section>
            <section class="acceso__panel">
                <div class="acceso__controles"><ui:tema/></div>
                <div class="columna">
                    <div class="tarjeta-acceso"><jsp:doBody/></div>
                </div>
            </section>
        </div>
    </c:when>
    <c:otherwise>
        <div class="aplicacion">
            <%-- Cajón del menú en pantallas estrechas: sin JavaScript, la etiqueta .alternar-menu__velo lo cierra. --%>
            <input type="checkbox" id="alternar-menu" class="alternar-menu">
            <label class="alternar-menu__velo" for="alternar-menu" aria-hidden="true"></label>
            <aside class="barra-lateral">
                <ui:marca lema="Mashup · Grupo 8"/>
                <nav class="lateral-nav" aria-label="Módulos del Mashup">
                    <span class="lateral-nav__titulo">General</span>
                    <a class="lateral-nav__enlace${activa == 'dashboard' ? ' is-activo' : ''}" href="${base}/mashup/dashboard"${activa == 'dashboard' ? ' aria-current="page"' : ''}><ui:icono nombre="layout-dashboard"/>Panel principal</a>
                    <c:if test="${not usuario.admin}">
                        <span class="lateral-nav__titulo">Mis finanzas</span>
                        <a class="lateral-nav__enlace${activa == 'cuentas' ? ' is-activo' : ''}" href="${base}/mashup/cuentas"${activa == 'cuentas' ? ' aria-current="page"' : ''}><ui:icono nombre="wallet"/>Mis cuentas</a>
                        <a class="lateral-nav__enlace${activa == 'movimientos' ? ' is-activo' : ''}" href="${base}/mashup/movimientos"${activa == 'movimientos' ? ' aria-current="page"' : ''}><ui:icono nombre="arrow-left-right"/>Movimientos</a>
                        <a class="lateral-nav__enlace${activa == 'conversion' ? ' is-activo' : ''}" href="${base}/mashup/conversion"${activa == 'conversion' ? ' aria-current="page"' : ''}><ui:icono nombre="coins"/>Conversión</a>
                        <a class="lateral-nav__enlace${activa == 'pago-qr' ? ' is-activo' : ''}" href="${base}/mashup/pago-qr"${activa == 'pago-qr' ? ' aria-current="page"' : ''}><ui:icono nombre="qr-code"/>Pagar con QR</a>
                        <a class="lateral-nav__enlace${activa == 'historial' ? ' is-activo' : ''}" href="${base}/mashup/pagos/historial"${activa == 'historial' ? ' aria-current="page"' : ''}><ui:icono nombre="history"/>Historial de pagos</a>
                    </c:if>
                    <c:if test="${usuario.admin}">
                        <span class="lateral-nav__titulo">Administración</span>
                        <a class="lateral-nav__enlace${activa == 'comercios' ? ' is-activo' : ''}" href="${base}/mashup/admin/comercios"${activa == 'comercios' ? ' aria-current="page"' : ''}><ui:icono nombre="store"/>Comercios</a>
                    </c:if>
                    <span class="lateral-nav__titulo">Servicios</span>
                    <a class="lateral-nav__enlace${activa == 'agencias' ? ' is-activo' : ''}" href="${base}/mashup/agencias"${activa == 'agencias' ? ' aria-current="page"' : ''}><ui:icono nombre="map-pin"/>Agencias y rutas</a>
                    <a class="lateral-nav__enlace${activa == 'perfil' ? ' is-activo' : ''}" href="${base}/mashup/perfil"${activa == 'perfil' ? ' aria-current="page"' : ''}><ui:icono nombre="user"/>Mi perfil</a>
                </nav>
                <div class="barra-lateral__equipo">
                    <strong>Grupo 8 · Arquitectura de Software</strong>
                    Kevin Asmal · Josué Guallichico · Juan Granda
                </div>
            </aside>
            <div class="principal">
                <header class="cabecera">
                    <label class="cabecera__menu" for="alternar-menu" title="Mostrar u ocultar el menú"><ui:icono nombre="menu"/></label>
                    <p class="cabecera__titulo"><c:out value="${titulo}"/></p>
                    <div class="cabecera__acciones">
                        <c:if test="${not empty usuario}">
                            <span class="cabecera__usuario"><ui:icono nombre="user"/><span><c:out value="${usuario.nombre}"/></span></span>
                        </c:if>
                        <ui:tema/>
                        <c:if test="${not empty usuario}">
                            <form class="cabecera__salida" method="post" action="${base}/mashup/logout">
                                <ui:csrf/>
                                <button type="submit" class="boton boton--secundario"><ui:icono nombre="log-out"/>Cerrar sesión</button>
                            </form>
                        </c:if>
                    </div>
                </header>
                <main class="contenido${empty ancho ? '' : ' contenido--'}${ancho}">
                    <div class="columna">
                        <h1 class="encabezado">
                            <c:if test="${not empty icono}"><ui:icono nombre="${icono}"/></c:if>
                            <c:out value="${titulo}"/>
                        </h1>
                        <jsp:doBody/>
                    </div>
                </main>
                <footer class="pie">
                    <span>EurekaBank · Grupo 8 · Arquitectura de Software</span>
                    <span>Kevin Asmal · Josué Guallichico · Juan Granda</span>
                </footer>
            </div>
        </div>
    </c:otherwise>
</c:choose>
<script src="${base}/recursos/mashup/js/app.js"></script>
<script src="${base}/recursos/js/tema.js"></script>
</body>
</html>
