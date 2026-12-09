<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="nombre" required="true" description="id del símbolo en recursos/img/iconos.svg (Lucide)" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<svg class="icono" aria-hidden="true" focusable="false"><use href="${pageContext.request.contextPath}/recursos/img/iconos.svg#${fn:escapeXml(nombre)}"/></svg>
