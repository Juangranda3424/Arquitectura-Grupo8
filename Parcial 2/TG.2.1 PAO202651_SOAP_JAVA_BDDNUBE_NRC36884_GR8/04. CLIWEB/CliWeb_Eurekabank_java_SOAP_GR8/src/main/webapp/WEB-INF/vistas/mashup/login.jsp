<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<ui:pantalla titulo="Iniciar sesión" modo="acceso">
    <h1 class="encabezado encabezado--aplicacion"><ui:icono nombre="landmark"/>EurekaBank Mashup</h1>
    <p class="subtitulo">Servicios complementarios: cuentas, pagos por QR, conversión y agencias.</p>
    <c:if test="${param.salida == '1'}">
        <ui:mensaje tipo="exito" texto="Sesión cerrada correctamente"/>
    </c:if>
    <c:if test="${param.expirada == '1'}">
        <ui:mensaje texto="El formulario expiró. Vuelva a intentarlo"/>
    </c:if>
    <c:if test="${param.invalida == '1'}">
        <ui:mensaje texto="Su sesión ya no es válida, inicie sesión nuevamente"/>
    </c:if>
    <form class="formulario formulario--plano" method="post" action="${pageContext.request.contextPath}/mashup/login">
        <ui:csrf/>
        <ui:campo id="username" etiqueta="Usuario" valor="${username}" maximo="50"
                  autocomplete="username" autofocus="${true}"/>
        <ui:campo id="password" etiqueta="Contraseña" tipo="password" maximo="72"
                  autocomplete="current-password"/>
        <div class="acciones">
            <button type="submit" class="boton boton--primario">Iniciar sesión</button>
            <a class="boton boton--secundario" href="${pageContext.request.contextPath}/login">SOA</a>
        </div>
    </form>
    <ui:mensaje texto="${error}"/>
</ui:pantalla>
