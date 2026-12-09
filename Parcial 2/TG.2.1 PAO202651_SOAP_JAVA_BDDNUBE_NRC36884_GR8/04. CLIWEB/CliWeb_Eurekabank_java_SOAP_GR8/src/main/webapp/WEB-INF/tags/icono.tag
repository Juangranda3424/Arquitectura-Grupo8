<%@ tag description="Icono del sprite vectorial compartido: recursos/img/iconos.svg (símbolos de Lucide, licencia ISC)." pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="nombre" required="true" description="id del símbolo del sprite, p. ej. wallet, qr-code, sun" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<svg class="icono" aria-hidden="true" focusable="false"><use href="${pageContext.request.contextPath}/recursos/img/iconos.svg#${fn:escapeXml(nombre)}"/></svg>
