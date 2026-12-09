<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="texto" required="false" %>
<%@ attribute name="tipo" required="false" description="error (por defecto) o exito" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${not empty texto}">
    <p class="mensaje mensaje--${empty tipo ? 'error' : tipo}" role="${tipo == 'exito' ? 'status' : 'alert'}">
        <c:out value="${texto}"/>
    </p>
</c:if>
