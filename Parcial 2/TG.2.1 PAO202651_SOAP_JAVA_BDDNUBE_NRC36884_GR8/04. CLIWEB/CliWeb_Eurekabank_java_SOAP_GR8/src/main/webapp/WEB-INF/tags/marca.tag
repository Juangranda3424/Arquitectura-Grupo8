<%@ tag description="Marca de la aplicación: monograma «E» + «EurekaBank» + «Grupo 8 · Arquitectura de Software». Con enlace (ruta relativa al contexto) es un enlace; sin él, solo el rótulo." pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="enlace" required="false" description="Ruta relativa al contexto, p. ej. /menu. Sin ella no es un enlace." %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:choose>
    <c:when test="${not empty enlace}">
        <a class="marca" href="${pageContext.request.contextPath}${enlace}">
            <ui:logo/>
            <span class="marca__texto">
                <span class="marca__nombre">EurekaBank</span>
                <span class="marca__sub">Grupo 8 · Arquitectura de Software</span>
            </span>
        </a>
    </c:when>
    <c:otherwise>
        <span class="marca">
            <ui:logo/>
            <span class="marca__texto">
                <span class="marca__nombre">EurekaBank</span>
                <span class="marca__sub">Grupo 8 · Arquitectura de Software</span>
            </span>
        </span>
    </c:otherwise>
</c:choose>
