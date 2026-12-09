<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Confirmar pago" icono="shield-check" activo="pago-qr">
    <ui:mensaje texto="${error}"/>

    <dl class="panel datos">
        <dt>Establecimiento</dt>
        <dd><c:out value="${comercio.nombre}"/></dd>
        <dt>RUC</dt>
        <dd><c:out value="${comercio.ruc}"/></dd>
        <dt>Dirección</dt>
        <dd><c:out value="${comercio.direccion}"/></dd>
    </dl>

    <c:choose>
        <c:when test="${empty cuentas}">
            <ui:mensaje texto="No tiene cuentas activas para pagar"/>
        </c:when>
        <c:otherwise>
            <h2 class="titulo-seccion">Datos del pago</h2>
            <form class="formulario" method="post" action="${base}/mashup/pago/confirmar">
                <ui:csrf/>
                <input type="hidden" name="token" value="${fn:escapeXml(token)}">
                <input type="hidden" name="clave" value="${fn:escapeXml(clave)}">
                <div class="grupo">
                    <label for="idCuenta">Cuenta de origen</label>
                    <select class="campo" id="idCuenta" name="idCuenta" required>
                        <c:forEach var="cuenta" items="${cuentas}">
                            <option value="${cuenta.id}">
                                <c:out value="${cuenta.numero} - ${cuenta.moneda} ${cuenta.saldoTexto}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="grupo">
                    <label for="importe">Importe a pagar (USD)</label>
                    <input class="campo" id="importe" name="importe" type="text" inputmode="decimal"
                           maxlength="17" placeholder="0.00" value="${fn:escapeXml(importe)}" required>
                </div>
                <p class="aviso">Revise el establecimiento y el importe antes de confirmar.</p>
                <div class="acciones">
                    <button type="submit" class="boton boton--primario">Confirmar pago</button>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/pago-qr"><ui:icono nombre="x"/>Cancelar</a>
</ui:pantalla>
