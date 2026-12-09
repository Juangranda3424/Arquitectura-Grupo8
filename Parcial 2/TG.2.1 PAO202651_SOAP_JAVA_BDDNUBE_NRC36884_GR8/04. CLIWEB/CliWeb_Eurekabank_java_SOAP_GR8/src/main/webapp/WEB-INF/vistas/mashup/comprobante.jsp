<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Comprobante de pago" icono="receipt-text" activo="historial">
    <dl class="panel datos">
        <dt>Institución</dt>
        <dd>EurekaBank</dd>
        <dt>Referencia</dt>
        <dd><c:out value="${pago.referencia}"/></dd>
        <dt>Cliente</dt>
        <dd><c:out value="${pago.cliente}"/></dd>
        <dt>Establecimiento</dt>
        <dd><c:out value="${pago.comercio}"/></dd>
        <dt>Importe</dt>
        <dd><c:out value="${pago.importeTexto}"/></dd>
        <dt>Tipo de operación</dt>
        <dd>Pago QR</dd>
        <dt>Cuenta de origen</dt>
        <dd><c:out value="${pago.cuentaOrigen}"/></dd>
        <dt>Estado</dt>
        <dd><span class="pastilla pastilla--exito"><c:out value="${pago.estado}"/></span></dd>
        <dt>Fecha</dt>
        <dd><c:out value="${pago.fechaTexto}"/></dd>
    </dl>
    <div class="acciones">
        <a class="boton boton--primario" href="${base}/mashup/pagos/historial">Historial de pagos</a>
    </div>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
