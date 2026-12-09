<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.mashupCsrf)}">
