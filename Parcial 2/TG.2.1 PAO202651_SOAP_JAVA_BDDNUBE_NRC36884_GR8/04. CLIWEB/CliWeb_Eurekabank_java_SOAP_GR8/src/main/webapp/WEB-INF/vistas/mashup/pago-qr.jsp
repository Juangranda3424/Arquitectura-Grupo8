<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Pagar con QR" icono="qr-code" activo="pago-qr">
    <ui:mensaje texto="${error}"/>
    <p class="aviso">Enfoque el código QR del establecimiento con la cámara o cargue una imagen del código.</p>
    <div id="lector" class="panel lector" data-destino="${base}/mashup/pago/qr"></div>
    <p id="mensajeLector" class="mensaje" role="alert" hidden></p>

    <h2 class="titulo-seccion">O introduzca el código manualmente</h2>
    <form class="formulario" method="get" action="${base}/mashup/pago/qr">
        <ui:campo id="token" etiqueta="Código del establecimiento" maximo="60"/>
        <div class="acciones">
            <button type="submit" class="boton boton--primario">Buscar establecimiento</button>
        </div>
    </form>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>

    <script src="https://unpkg.com/html5-qrcode@2.3.8/html5-qrcode.min.js"
            integrity="sha384-c9d8RFSL+u3exBOJ4Yp3HUJXS4znl9f+z66d1y54ig+ea249SpqR+w1wyvXz/lk+"
            crossorigin="anonymous"></script>
    <script src="${base}/recursos/mashup/js/pago-qr.js"></script>
</ui:pantalla>
