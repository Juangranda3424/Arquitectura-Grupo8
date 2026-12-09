<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Historial de pagos" icono="history" ancho="completo" activa="historial">
    <c:choose>
        <c:when test="${empty pagos}">
            <p class="panel">Todavía no ha realizado pagos con QR.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla">
                <table>
                    <thead>
                        <tr>
                            <th>Fecha</th>
                            <th>Establecimiento</th>
                            <th class="numero">Importe</th>
                            <th>Estado</th>
                            <th>Comprobante</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${pagos}">
                            <tr>
                                <td><c:out value="${p.fechaTexto}"/></td>
                                <td><c:out value="${p.comercio}"/></td>
                                <td class="numero"><c:out value="${p.importeTexto}"/></td>
                                <td><span class="pildora"><c:out value="${p.estado}"/></span></td>
                                <td><a href="${base}/mashup/pago/comprobante?referencia=${fn:escapeXml(p.referencia)}">Ver</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
    <a class="boton boton--secundario boton--salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
