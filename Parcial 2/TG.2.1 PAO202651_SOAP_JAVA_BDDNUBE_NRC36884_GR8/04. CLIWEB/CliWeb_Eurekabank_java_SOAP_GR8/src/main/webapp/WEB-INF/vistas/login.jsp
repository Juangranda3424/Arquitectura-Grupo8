<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<%-- Acceso (pantalla dividida: panel de marca + tarjeta del formulario). Atributos que entrega LoginControlador:
     «error» (mensaje), «usuario» (se conserva) e «invalido» (campo con error). --%>
<ui:pantalla titulo="${Textos.TITULO_LOGIN}">
    <ui:formulario accion="/login" ocupado="${Textos.INICIANDO_SESION}" clase="formulario formulario--plano">
        <ui:encabezado aplicacion="true"><c:out value="${Textos.TITULO_LOGIN}"/></ui:encabezado>
        <p class="subtitulo">Ingrese con su usuario y clave de empleado. Grupo 8 · Arquitectura de Software.</p>
        <ui:campo id="usuario" etiqueta="${Textos.USUARIO}" valor="${usuario}" autocomplete="username"
                  autofocus="${invalido != 'clave'}" invalido="${invalido == 'usuario'}"/>
        <ui:campo id="clave" etiqueta="${Textos.CLAVE}" tipo="password" autocomplete="current-password"
                  autofocus="${invalido == 'clave'}" invalido="${invalido == 'clave'}"/>
        <%-- Acceso al Mashup: tiene su propio login y sus propias credenciales --%>
        <ui:fila-botones>
            <ui:boton>${Textos.INICIAR_SESION}</ui:boton>
            <ui:boton tipo="secundario" href="/mashup/login">Mashup</ui:boton>
        </ui:fila-botones>
        <ui:mensaje mensaje="${error}"/>
    </ui:formulario>
</ui:pantalla>
