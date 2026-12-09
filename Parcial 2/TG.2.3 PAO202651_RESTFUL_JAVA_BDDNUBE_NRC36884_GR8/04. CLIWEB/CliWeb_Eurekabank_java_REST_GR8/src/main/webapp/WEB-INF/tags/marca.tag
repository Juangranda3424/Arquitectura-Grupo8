<%@ tag description="Marca del grupo 8: monograma «E» vectorial en un cuadrado redondeado con degradado índigo→violeta, nombre de la aplicación y lema. Sin imágenes de mapa de bits." pageEncoding="UTF-8" %>
<%@ attribute name="lema" required="false" description="Línea bajo el nombre (por defecto, el lema del grupo)." %>
<%@ attribute name="compacta" type="java.lang.Boolean" required="false" description="true para ocultar el lema." %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<span class="marca">
    <svg class="marca__logo" viewBox="0 0 48 48" role="img" aria-label="EurekaBank">
        <defs>
            <linearGradient id="marcaEurekaBank" x1="0" y1="0" x2="1" y2="1">
                <stop offset="0" stop-color="#4F46E5"/>
                <stop offset="1" stop-color="#7C3AED"/>
            </linearGradient>
        </defs>
        <rect width="48" height="48" rx="14" fill="url(#marcaEurekaBank)"/>
        <path d="M32 15H20a3 3 0 0 0-3 3v12a3 3 0 0 0 3 3h12" fill="none" stroke="#FFFFFF" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
        <path d="M17 24h11" fill="none" stroke="#FFFFFF" stroke-width="4" stroke-linecap="round"/>
    </svg>
    <span class="marca__texto">
        <span class="marca__nombre"><c:out value="${initParam.nombreAplicacion}"/></span>
        <c:if test="${not compacta}">
            <span class="marca__lema"><c:out value="${empty lema ? 'Grupo 8 · Arquitectura de Software' : lema}"/></span>
        </c:if>
    </span>
</span>
