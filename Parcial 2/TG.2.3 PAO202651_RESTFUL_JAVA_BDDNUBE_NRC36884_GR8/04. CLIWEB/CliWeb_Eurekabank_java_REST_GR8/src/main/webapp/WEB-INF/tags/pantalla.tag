<%@ tag description="Estructura común de toda pantalla: cabecera HTML con el tema fijado antes de pintar, barra lateral de navegación, cabecera con el usuario y el botón de tema, contenido y pie del grupo. Modo «acceso»: pantalla dividida (panel de marca con degradado + tarjeta del formulario)." pageEncoding="UTF-8" body-content="scriptless" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%@ attribute name="titulo" required="true" description="Título de la pestaña y de la cabecera (se completa con el nombre de la aplicación)." %>
<%@ attribute name="modo" required="false" description="acceso (pantalla dividida) o aplicacion (por defecto: barra lateral)." %>
<%@ attribute name="ancho" required="false" description="Solo en modo aplicacion: formulario (620; por defecto), amplio (880) o completo (1120)." %>
<%@ attribute name="activa" required="false" description="Clave de la opción del menú lateral que corresponde a esta pantalla: menu, deposito, retiro, transferencia, movimientos o mashup." %>
<%@ attribute name="usuario" required="false" description="Nombre del empleado en sesión, si la pantalla lo conoce." %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es" data-tema="${initParam.tema == 'tema-oscuro' ? 'oscuro' : 'claro'}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${titulo}"/> · <c:out value="${initParam.nombreAplicacion}"/></title>
    <%-- Tema antes de pintar (evita el destello del tema equivocado): preferencia guardada, luego la del sistema
         y, si no hay ninguna, la del context-param «tema» de WEB-INF/web.xml. Lo alterna recursos/js/tema.js. --%>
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
    <link rel="stylesheet" href="${base}/recursos/css/estilos.css">
</head>
<body>
<c:choose>
    <c:when test="${modo == 'acceso'}">
        <div class="acceso">
            <section class="acceso__marca">
                <ui:marca/>
                <p class="acceso__titular">Banca en línea, simple y segura</p>
                <ul class="acceso__lista">
                    <li><ui:icono nombre="deposito"/>Depósitos, retiros y transferencias</li>
                    <li><ui:icono nombre="movimientos"/>Consulta de movimientos al instante</li>
                    <li><ui:icono nombre="mashup"/>Mashup: cuentas, pagos QR, mapas y conversión</li>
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
                <ui:marca/>
                <nav class="lateral-nav" aria-label="Menú de la aplicación">
                    <span class="lateral-nav__titulo">General</span>
                    <a class="lateral-nav__enlace${activa == 'menu' ? ' is-activo' : ''}" href="${base}/menu"${activa == 'menu' ? ' aria-current="page"' : ''}><ui:icono nombre="panel"/><c:out value="${Textos.TITULO_MENU}"/></a>
                    <span class="lateral-nav__titulo">Operaciones</span>
                    <a class="lateral-nav__enlace${activa == 'deposito' ? ' is-activo' : ''}" href="${base}/deposito"${activa == 'deposito' ? ' aria-current="page"' : ''}><ui:icono nombre="deposito"/><c:out value="${Textos.OPCION_DEPOSITO}"/></a>
                    <a class="lateral-nav__enlace${activa == 'retiro' ? ' is-activo' : ''}" href="${base}/retiro"${activa == 'retiro' ? ' aria-current="page"' : ''}><ui:icono nombre="retiro"/><c:out value="${Textos.OPCION_RETIRO}"/></a>
                    <a class="lateral-nav__enlace${activa == 'transferencia' ? ' is-activo' : ''}" href="${base}/transferencia"${activa == 'transferencia' ? ' aria-current="page"' : ''}><ui:icono nombre="transferencia"/><c:out value="${Textos.OPCION_TRANSFERENCIA}"/></a>
                    <a class="lateral-nav__enlace${activa == 'movimientos' ? ' is-activo' : ''}" href="${base}/movimientos"${activa == 'movimientos' ? ' aria-current="page"' : ''}><ui:icono nombre="movimientos"/><c:out value="${Textos.OPCION_MOVIMIENTOS}"/></a>
                    <span class="lateral-nav__titulo">Integraciones</span>
                    <a class="lateral-nav__enlace${activa == 'mashup' ? ' is-activo' : ''}" href="${base}/mashup/login"${activa == 'mashup' ? ' aria-current="page"' : ''}><ui:icono nombre="mashup"/>Mashup</a>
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
                            <span class="cabecera__usuario"><ui:icono nombre="usuario"/><span><c:out value="${usuario}"/></span></span>
                        </c:if>
                        <ui:tema/>
                    </div>
                </header>
                <main class="contenido contenido--${empty ancho ? 'formulario' : ancho}">
                    <div class="columna">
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
<script src="${base}/recursos/js/app.js"></script>
<script src="${base}/recursos/js/tema.js"></script>
</body>
</html>
