<%@ tag description="Botón de modo claro/oscuro. El tema se fija antes de pintar en ui:pantalla y lo alterna recursos/js/tema.js (localStorage «eurekabank-tema»)." pageEncoding="UTF-8" body-content="empty" %>
<button type="button" class="boton-tema" data-tema-boton aria-pressed="false"
        aria-label="Cambiar al modo oscuro" title="Cambiar al modo oscuro">
    <svg class="icono boton-tema__sol" aria-hidden="true" focusable="false"><use href="${pageContext.request.contextPath}/recursos/img/iconos.svg#sol"/></svg>
    <svg class="icono boton-tema__luna" aria-hidden="true" focusable="false"><use href="${pageContext.request.contextPath}/recursos/img/iconos.svg#luna"/></svg>
</button>
