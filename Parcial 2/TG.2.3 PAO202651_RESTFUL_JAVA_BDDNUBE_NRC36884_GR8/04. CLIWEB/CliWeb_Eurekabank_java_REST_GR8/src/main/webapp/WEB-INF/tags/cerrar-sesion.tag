<%@ tag description="Botón secundario «Cerrar sesión» (POST /logout), separado 32 del bloque anterior. Va en toda pantalla protegida que ofrezca salir." pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<form class="acciones-salida" method="post" action="${pageContext.request.contextPath}/logout" data-ocupable>
    <button class="boton boton--secundario boton--ancho" type="submit"><ui:icono nombre="salir"/><c:out value="${Textos.CERRAR_SESION}"/></button>
</form>
