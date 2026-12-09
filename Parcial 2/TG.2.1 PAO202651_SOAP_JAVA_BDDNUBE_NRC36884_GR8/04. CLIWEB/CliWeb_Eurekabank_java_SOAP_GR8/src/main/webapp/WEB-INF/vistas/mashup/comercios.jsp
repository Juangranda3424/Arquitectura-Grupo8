<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Comercios" icono="store" ancho="completo" activo="comercios">
    <ui:mensaje tipo="exito" texto="${exito}"/>
    <ui:mensaje texto="${error}"/>

    <c:if test="${not empty seleccionado}">
        <div class="panel qr">
            <h2 class="titulo-seccion"><c:out value="${seleccionado.nombre}"/></h2>
            <img src="${base}/mashup/admin/qr/imagen?id=${seleccionado.idQR}" width="300" height="300"
                 alt="Código QR de pago del comercio">
            <p class="qr__texto"><c:out value="${seleccionado.contenidoQR}"/></p>
            <a class="boton boton--secundario" href="${base}/mashup/admin/qr/imagen?id=${seleccionado.idQR}"
               download="qr-comercio-${seleccionado.id}.png">Descargar imagen</a>
        </div>
    </c:if>

    <h2 class="titulo-seccion">Comercios registrados</h2>
    <div class="tabla-contenedor">
        <table class="tabla">
            <thead>
                <tr>
                    <th scope="col">Nombre</th>
                    <th scope="col">RUC</th>
                    <th scope="col">Cuenta receptora</th>
                    <th scope="col">Estado</th>
                    <th scope="col">Código QR</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="comercio" items="${comercios}">
                    <tr>
                        <td><c:out value="${comercio.nombre}"/></td>
                        <td><c:out value="${comercio.ruc}"/></td>
                        <td><c:out value="${comercio.numeroCuenta}"/></td>
                        <td>
                            <span class="pastilla${comercio.activo ? ' pastilla--exito' : ' pastilla--aviso'}"><c:out value="${comercio.estado}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty comercio.idQR}">
                                    <a href="${base}/mashup/admin/comercios?qr=${comercio.idQR}">Ver QR</a>
                                </c:when>
                                <c:when test="${comercio.activo}">
                                    <form method="post" action="${base}/mashup/admin/qr/generar">
                                        <ui:csrf/>
                                        <input type="hidden" name="idComercio" value="${comercio.id}">
                                        <button type="submit" class="boton boton--secundario">Generar QR</button>
                                    </form>
                                </c:when>
                                <c:otherwise>No disponible</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <h2 class="titulo-seccion">Registrar comercio</h2>
    <form class="formulario" method="post" action="${base}/mashup/admin/comercios">
        <ui:csrf/>
        <ui:campo id="nombre" etiqueta="Nombre del comercio" valor="${solicitud.nombre}" maximo="80"/>
        <ui:campo id="ruc" etiqueta="RUC (13 dígitos)" valor="${solicitud.ruc}" maximo="13"/>
        <ui:campo id="direccion" etiqueta="Dirección" valor="${solicitud.direccion}" maximo="200"/>
        <ui:campo id="telefono" etiqueta="Teléfono (opcional)" tipo="tel" valor="${solicitud.telefono}"
                  maximo="15" opcional="${true}"/>
        <ui:campo id="correo" etiqueta="Correo" tipo="email" valor="${solicitud.correo}" maximo="120"/>
        <div class="acciones">
            <button type="submit" class="boton boton--primario">Registrar comercio</button>
        </div>
    </form>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>
</ui:pantalla>
