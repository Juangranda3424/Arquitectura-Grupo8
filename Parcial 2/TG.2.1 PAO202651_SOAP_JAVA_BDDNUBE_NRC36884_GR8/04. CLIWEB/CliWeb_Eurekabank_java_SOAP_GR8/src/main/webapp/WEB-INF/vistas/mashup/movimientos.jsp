<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Movimientos" icono="arrow-left-right" ancho="completo" activo="movimientos">
    <%-- El saldo va justo debajo del título --%>
    <c:if test="${not empty seleccionada}">
        <section class="saldo">
            Saldo disponible
            <strong><c:out value="${seleccionada.moneda} ${seleccionada.saldoTexto}"/></strong>
            <span>Cuenta <c:out value="${seleccionada.numero}"/></span>
        </section>
    </c:if>

    <c:if test="${empty cuentas}">
        <p class="panel">No tiene cuentas registradas.</p>
    </c:if>
    <c:if test="${not empty cuentas}">
        <form class="formulario" method="get" action="${base}/mashup/movimientos">
            <div class="grupo">
                <label for="cuenta">Cuenta</label>
                <select class="campo" id="cuenta" name="cuenta">
                    <c:forEach var="cuenta" items="${cuentas}">
                        <option value="${cuenta.id}" ${cuenta.id == seleccionada.id ? 'selected' : ''}>
                            <c:out value="${cuenta.numero} - ${cuenta.tipo} (${cuenta.moneda})"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="acciones">
                <button type="submit" class="boton boton--secundario">Consultar</button>
            </div>
        </form>
    </c:if>

    <ui:mensaje texto="${error}"/>

    <c:if test="${not empty seleccionada}">
        <c:if test="${not empty resultado}">
            <div class="tarjeta" role="status">
                <p class="tarjeta__titulo"><c:out value="${resultado.titulo}"/></p>
                <p class="tarjeta__monto ${resultado.salida ? 'resta' : 'suma'}"><c:out value="${resultado.montoTexto}"/></p>
                <p class="tarjeta__variacion"><c:out value="${resultado.variacionTexto}"/></p>
                <p class="tarjeta__pie"><c:out value="${resultado.pie}"/></p>
            </div>
        </c:if>

        <h2 class="titulo-seccion">Registrar operación</h2>
        <c:if test="${not seleccionada.activa}">
            <ui:mensaje texto="Esta cuenta está inactiva y no admite operaciones"/>
        </c:if>
        <form class="formulario" method="post" action="${base}/mashup/movimientos">
            <ui:csrf/>
            <input type="hidden" name="idCuenta" value="${seleccionada.id}">
            <div class="grupo">
                <label for="tipo">Operación</label>
                <select class="campo" id="tipo" name="tipo">
                    <option value="DEPOSITO">Depósito</option>
                    <option value="RETIRO">Retiro</option>
                </select>
            </div>
            <div class="grupo">
                <label for="valor">Valor</label>
                <input class="campo" id="valor" name="valor" type="text" inputmode="decimal"
                       maxlength="17" placeholder="0.00" value="${fn:escapeXml(valor)}" required>
            </div>
            <div class="acciones">
                <button type="submit" class="boton boton--primario">Registrar</button>
            </div>
        </form>

        <h2 class="titulo-seccion">Historial</h2>
        <c:choose>
            <c:when test="${empty movimientos}">
                <p class="panel">La cuenta no tiene movimientos.</p>
            </c:when>
            <c:otherwise>
                <div class="tabla-contenedor">
                    <table class="tabla">
                        <thead>
                            <tr>
                                <th scope="col">Fecha</th>
                                <th scope="col">Tipo</th>
                                <th scope="col">Descripción</th>
                                <th scope="col" class="numero">Valor</th>
                                <th scope="col" class="numero">Saldo</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="m" items="${movimientos}">
                                <tr>
                                    <td><c:out value="${m.fechaTexto}"/></td>
                                    <td><c:out value="${m.tipoTexto}"/></td>
                                    <td><c:out value="${m.descripcion}"/></td>
                                    <td class="numero ${m.salida ? 'resta' : 'suma'}"><c:out value="${m.valorTexto}"/></td>
                                    <td class="numero"><c:out value="${m.saldoTexto}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
