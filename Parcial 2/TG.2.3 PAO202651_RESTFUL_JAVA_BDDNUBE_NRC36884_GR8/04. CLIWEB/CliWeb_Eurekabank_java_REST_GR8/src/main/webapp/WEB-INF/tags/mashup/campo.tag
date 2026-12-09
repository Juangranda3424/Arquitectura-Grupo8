<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="etiqueta" required="true" %>
<%@ attribute name="tipo" required="false" %>
<%@ attribute name="valor" required="false" %>
<%@ attribute name="autocomplete" required="false" %>
<%@ attribute name="maximo" required="false" %>
<%@ attribute name="autofocus" required="false" type="java.lang.Boolean" %>
<%@ attribute name="opcional" required="false" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<div class="grupo">
    <label for="${id}"><c:out value="${etiqueta}"/></label>
    <input class="campo" id="${id}" name="${id}" type="${empty tipo ? 'text' : tipo}"
           value="${fn:escapeXml(valor)}"
           <c:if test="${not opcional}">required</c:if>
           <c:if test="${not empty autocomplete}">autocomplete="${autocomplete}"</c:if>
           <c:if test="${not empty maximo}">maxlength="${maximo}"</c:if>
           <c:if test="${autofocus}">autofocus</c:if>>
</div>
