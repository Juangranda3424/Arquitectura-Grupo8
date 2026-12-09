<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Mis cuentas" icono="wallet" ancho="completo" activo="cuentas">
    <c:choose>
        <c:when test="${empty cuentas}">
            <p class="panel">No tiene cuentas registradas.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                        <tr>
                            <th scope="col">Número</th>
                            <th scope="col">Tipo</th>
                            <th scope="col">Estado</th>
                            <th scope="col">Moneda</th>
                            <th scope="col" class="numero">Saldo disponible</th>
                            <th scope="col">Detalle</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cuenta" items="${cuentas}">
                            <tr>
                                <td><c:out value="${cuenta.numero}"/></td>
                                <td><c:out value="${cuenta.tipo}"/></td>
                                <td>
                                    <span class="pastilla${fn:contains(fn:toLowerCase(cuenta.estado), 'activ') ? ' pastilla--exito' : ''}"><c:out value="${cuenta.estado}"/></span>
                                </td>
                                <td><c:out value="${cuenta.moneda}"/></td>
                                <td class="numero"><c:out value="${cuenta.saldoTexto}"/></td>
                                <td><a href="${base}/mashup/movimientos?cuenta=${cuenta.id}">Movimientos</a></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
