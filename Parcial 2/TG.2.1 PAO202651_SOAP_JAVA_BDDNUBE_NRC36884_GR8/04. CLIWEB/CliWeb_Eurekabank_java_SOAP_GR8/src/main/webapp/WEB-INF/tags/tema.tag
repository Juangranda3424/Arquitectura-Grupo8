<%@ tag description="Botón de cambio de tema claro/oscuro. Muestra el icono del modo al que se cambia; recursos/js/tema.js lo aplica y lo recuerda en localStorage (el tema inicial lo pone el servidor antes del primer pintado)." pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<button type="button" class="boton-icono" data-tema-toggle aria-pressed="false"
        aria-label="Activar modo oscuro" title="Activar modo oscuro">
    <svg class="icono" data-tema-icono="sol" aria-hidden="true" focusable="false" hidden><use href="${base}/recursos/img/iconos.svg#sol"/></svg>
    <svg class="icono" data-tema-icono="luna" aria-hidden="true" focusable="false"><use href="${base}/recursos/img/iconos.svg#luna"/></svg>
</button>
