<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Mis cuentas" icono="wallet" ancho="completo" activa="cuentas">
    <c:choose>
        <c:when test="${empty cuentas}">
            <p class="panel">No tiene cuentas registradas.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla">
                <table>
                    <thead>
                        <tr>
                            <th>Número</th>
                            <th>Tipo</th>
                            <th>Estado</th>
                            <th>Moneda</th>
                            <th class="numero">Saldo disponible</th>
                            <th>Detalle</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cuenta" items="${cuentas}">
                            <tr>
                                <td><c:out value="${cuenta.numero}"/></td>
                                <td><c:out value="${cuenta.tipo}"/></td>
                                <td><span class="pildora ${cuenta.activa ? 'pildora--exito' : 'pildora--error'}"><c:out value="${cuenta.estado}"/></span></td>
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
    <a class="boton boton--secundario boton--salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
