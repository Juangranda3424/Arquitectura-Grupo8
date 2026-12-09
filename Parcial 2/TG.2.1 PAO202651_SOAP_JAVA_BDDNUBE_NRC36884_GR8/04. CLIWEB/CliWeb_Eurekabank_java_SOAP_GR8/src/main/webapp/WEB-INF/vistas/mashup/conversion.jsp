<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="destinoElegido" value="${empty param.destino ? 'EUR' : param.destino}"/>
<c:set var="origenElegido" value="${empty param.origen ? 'USD' : param.origen}"/>
<ui:pantalla titulo="Conversión monetaria" icono="coins" activo="conversion">

    <ui:mensaje texto="${error}"/>

    <c:if test="${not empty seleccionada}">
        <section class="saldo">
            Saldo de la cuenta <c:out value="${seleccionada.numero}"/>
            <strong><c:out value="${seleccionada.moneda} ${seleccionada.saldoTexto}"/></strong>
        </section>
    </c:if>

    <c:if test="${not empty conversion}">
        <div class="resultado" role="status">
            <p><c:out value="${conversion.importeTexto}"/> equivale a</p>
            <p class="resultado__valor"><c:out value="${conversion.resultadoTexto}"/></p>
            <p><c:out value="${conversion.tasaTexto}"/></p>
            <p class="resultado__fecha">
                <c:choose>
                    <c:when test="${empty conversion.fechaTexto}">Misma moneda: no se consultó la tasa</c:when>
                    <c:otherwise>Tasa de referencia del <c:out value="${conversion.fechaTexto}"/></c:otherwise>
                </c:choose>
            </p>
        </div>
    </c:if>

    <c:if test="${not empty cuentas}">
        <h2 class="titulo-seccion">Convertir el saldo de una cuenta</h2>
        <form class="formulario" method="get" action="${base}/mashup/conversion">
            <div class="grupo">
                <label for="cuenta">Cuenta</label>
                <select class="campo" id="cuenta" name="cuenta">
                    <c:forEach var="cuenta" items="${cuentas}">
                        <option value="${cuenta.id}" ${cuenta.id == seleccionada.id ? 'selected' : ''}>
                            <c:out value="${cuenta.numero} - ${cuenta.moneda} ${cuenta.saldoTexto}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="grupo">
                <label for="destinoCuenta">Moneda de destino</label>
                <select class="campo" id="destinoCuenta" name="destino">
                    <c:forEach var="moneda" items="${monedas}">
                        <option ${moneda == destinoElegido ? 'selected' : ''}>${moneda}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="acciones">
                <button type="submit" class="boton boton--primario">Convertir saldo</button>
            </div>
        </form>
    </c:if>

    <h2 class="titulo-seccion">Convertir un importe</h2>
    <form class="formulario" method="get" action="${base}/mashup/conversion">
        <div class="grupo">
            <label for="importe">Importe</label>
            <input class="campo" id="importe" name="importe" type="text" inputmode="decimal"
                   maxlength="17" placeholder="0.00" value="${fn:escapeXml(param.importe)}" required>
        </div>
        <div class="grupo">
            <label for="origen">Moneda de origen</label>
            <select class="campo" id="origen" name="origen">
                <c:forEach var="moneda" items="${monedas}">
                    <option ${moneda == origenElegido ? 'selected' : ''}>${moneda}</option>
                </c:forEach>
            </select>
        </div>
        <div class="grupo">
            <label for="destino">Moneda de destino</label>
            <select class="campo" id="destino" name="destino">
                <c:forEach var="moneda" items="${monedas}">
                    <option ${moneda == destinoElegido ? 'selected' : ''}>${moneda}</option>
                </c:forEach>
            </select>
        </div>
        <div class="acciones">
            <button type="submit" class="boton boton--secundario">Convertir importe</button>
        </div>
    </form>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
