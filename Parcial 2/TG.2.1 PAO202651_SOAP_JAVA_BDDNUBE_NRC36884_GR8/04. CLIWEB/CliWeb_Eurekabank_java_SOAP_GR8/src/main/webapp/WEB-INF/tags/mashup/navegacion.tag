<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="activo" required="false" description="Módulo resaltado: panel, cuentas, movimientos, conversion, pago-qr, historial, comercios, agencias o perfil." %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<%@ taglib prefix="comun" tagdir="/WEB-INF/tags" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<%-- Los módulos y sus roles son los mismos que arma DashboardMashupServlet.opcionesPara; el filtro del Mashup
     (RutasMashup) es quien autoriza cada ruta. Bajo 900 px es un cajón que abre recursos/js/tema.js. --%>
<aside class="barra-lateral" id="menu-lateral" aria-label="Navegación del Mashup">
    <div class="barra-lateral__marca">
        <comun:marca enlace="/mashup/dashboard"/>
    </div>

    <nav class="navegacion" aria-label="Módulos del Mashup">
        <a class="navegacion__enlace" href="${base}/mashup/dashboard"<c:if test="${activo == 'panel'}"> aria-current="page"</c:if>>
            <ui:icono nombre="layout-dashboard"/><span>Panel principal</span>
        </a>

        <c:if test="${not sessionScope.mashupUsuario.admin}">
            <span class="navegacion__titulo">Mi banca</span>
            <a class="navegacion__enlace" href="${base}/mashup/cuentas"<c:if test="${activo == 'cuentas'}"> aria-current="page"</c:if>>
                <ui:icono nombre="wallet"/><span>Mis cuentas</span>
            </a>
            <a class="navegacion__enlace" href="${base}/mashup/movimientos"<c:if test="${activo == 'movimientos'}"> aria-current="page"</c:if>>
                <ui:icono nombre="arrow-left-right"/><span>Movimientos</span>
            </a>
            <a class="navegacion__enlace" href="${base}/mashup/conversion"<c:if test="${activo == 'conversion'}"> aria-current="page"</c:if>>
                <ui:icono nombre="coins"/><span>Conversión monetaria</span>
            </a>
            <a class="navegacion__enlace" href="${base}/mashup/pago-qr"<c:if test="${activo == 'pago-qr'}"> aria-current="page"</c:if>>
                <ui:icono nombre="qr-code"/><span>Pagar con QR</span>
            </a>
            <a class="navegacion__enlace" href="${base}/mashup/pagos/historial"<c:if test="${activo == 'historial'}"> aria-current="page"</c:if>>
                <ui:icono nombre="history"/><span>Historial de pagos</span>
            </a>
        </c:if>

        <c:if test="${sessionScope.mashupUsuario.admin}">
            <span class="navegacion__titulo">Administración</span>
            <a class="navegacion__enlace" href="${base}/mashup/admin/comercios"<c:if test="${activo == 'comercios'}"> aria-current="page"</c:if>>
                <ui:icono nombre="store"/><span>Comercios</span>
            </a>
        </c:if>

        <span class="navegacion__titulo">Servicios</span>
        <a class="navegacion__enlace" href="${base}/mashup/agencias"<c:if test="${activo == 'agencias'}"> aria-current="page"</c:if>>
            <ui:icono nombre="map-pin"/><span>Agencias y rutas</span>
        </a>
        <a class="navegacion__enlace" href="${base}/mashup/perfil"<c:if test="${activo == 'perfil'}"> aria-current="page"</c:if>>
            <ui:icono nombre="user"/><span>Mi perfil</span>
        </a>
    </nav>

    <div class="barra-lateral__pie">
        <p class="barra-lateral__miembros">Kevin Asmal · Josué Guallichico · Juan Granda</p>
        <form method="post" action="${base}/mashup/logout">
            <ui:csrf/>
            <button class="barra-lateral__salir" type="submit">
                <ui:icono nombre="log-out"/>Cerrar sesión
            </button>
        </form>
    </div>
</aside>
