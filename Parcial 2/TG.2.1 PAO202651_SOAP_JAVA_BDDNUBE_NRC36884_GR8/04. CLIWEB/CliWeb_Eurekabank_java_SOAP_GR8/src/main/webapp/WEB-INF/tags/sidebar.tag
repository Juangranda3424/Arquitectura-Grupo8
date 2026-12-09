<%@ tag description="Barra lateral del cliente SOA: marca, navegación de las pantallas de banca y salida. Bajo 900 px se abre como cajón (recursos/js/tema.js)." pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="activo" required="false" description="Sección resaltada: inicio, deposito, retiro, transferencia o movimientos." %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<aside class="barra-lateral" id="menu-lateral" aria-label="Navegación principal">
    <div class="barra-lateral__marca">
        <ui:marca enlace="/menu"/>
    </div>

    <nav class="navegacion" aria-label="Pantallas de banca">
        <span class="navegacion__titulo">Banca</span>
        <a class="navegacion__enlace" href="${base}/menu"<c:if test="${activo == 'inicio'}"> aria-current="page"</c:if>>
            <ui:icono nombre="house"/><span>Inicio</span>
        </a>
        <a class="navegacion__enlace" href="${base}/deposito"<c:if test="${activo == 'deposito'}"> aria-current="page"</c:if>>
            <ui:icono nombre="circle-plus"/><span><c:out value="${Textos.OPCION_DEPOSITO}"/></span>
        </a>
        <a class="navegacion__enlace" href="${base}/retiro"<c:if test="${activo == 'retiro'}"> aria-current="page"</c:if>>
            <ui:icono nombre="circle-minus"/><span><c:out value="${Textos.OPCION_RETIRO}"/></span>
        </a>
        <a class="navegacion__enlace" href="${base}/transferencia"<c:if test="${activo == 'transferencia'}"> aria-current="page"</c:if>>
            <ui:icono nombre="send"/><span><c:out value="${Textos.OPCION_TRANSFERENCIA}"/></span>
        </a>
        <a class="navegacion__enlace" href="${base}/movimientos"<c:if test="${activo == 'movimientos'}"> aria-current="page"</c:if>>
            <ui:icono nombre="list"/><span><c:out value="${Textos.OPCION_MOVIMIENTOS}"/></span>
        </a>

        <span class="navegacion__titulo">Mashup</span>
        <a class="navegacion__enlace" href="${base}/mashup/dashboard">
            <ui:icono nombre="layout-dashboard"/><span>Panel Mashup</span>
        </a>
    </nav>

    <div class="barra-lateral__pie">
        <p class="barra-lateral__miembros">Kevin Asmal · Josué Guallichico · Juan Granda</p>
        <form method="post" action="${base}/logout">
            <button class="barra-lateral__salir" type="submit">
                <ui:icono nombre="log-out"/><c:out value="${Textos.CERRAR_SESION}"/>
            </button>
        </form>
    </div>
</aside>
