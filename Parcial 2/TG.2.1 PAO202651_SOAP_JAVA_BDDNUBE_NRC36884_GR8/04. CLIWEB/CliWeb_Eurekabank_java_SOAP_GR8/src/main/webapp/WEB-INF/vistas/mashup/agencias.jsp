<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags/mashup" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<ui:pantalla titulo="Agencias y rutas" icono="map-pin" ancho="mapa" activo="agencias">
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"
          integrity="sha384-sHL9NAb7lN7rfvG5lfHpm643Xkcjzp4jFvuavGOndn6pjVqS6ny56CAt3nsEVT4H"
          crossorigin="anonymous">
    <link rel="stylesheet" href="${base}/recursos/mashup/css/mapa.css">

    <div class="localizador" id="localizador" data-api="${base}/mashup/api/agencias">
        <section class="panel localizador__panel">
            <h2>1. Su ubicación</h2>
            <button type="button" id="btnUbicacion" class="boton boton--secundario bloque">Usar mi ubicación actual</button>
            <button type="button" id="btnMarcar" class="boton boton--secundario bloque">Marcar en el mapa</button>
            <details class="acordeon" id="manual">
                <summary>Digitar ubicación manualmente</summary>
                <form id="formCoordenadas" class="acordeon__contenido">
                    <div class="grupo">
                        <label for="coordenadas">Latitud y longitud</label>
                        <input class="campo" id="coordenadas" type="text" placeholder="-0.2910, -78.4770"
                               maxlength="40" aria-describedby="ayudaCoordenadas" required>
                        <p id="ayudaCoordenadas" class="aviso">Escriba la latitud y la longitud separadas por una coma. Ejemplo: -0.2910, -78.4770</p>
                    </div>
                    <button type="submit" class="boton boton--secundario bloque">Usar estas coordenadas</button>
                </form>
            </details>
            <p id="estadoUbicacion" class="mensaje" role="status">Todavía no se ha indicado su ubicación.</p>

            <h2>2. Agencia</h2>
            <div class="grupo">
                <label for="agencia">Seleccione una agencia</label>
                <select class="campo" id="agencia">
                    <option value="">Seleccione una agencia</option>
                </select>
            </div>
            <div id="datosAgencia"></div>

            <h2>3. Ruta</h2>
            <div class="grupo">
                <label for="criterio">Criterio de la mejor ruta</label>
                <select class="campo" id="criterio">
                    <option value="duration">Más rápida</option>
                    <option value="distance">Más corta</option>
                </select>
            </div>
            <button type="button" id="btnRutas" class="boton boton--primario bloque">Calcular rutas</button>
            <p id="mensajeRutas" class="mensaje" role="status" hidden></p>
            <div id="rutas"></div>
            <div id="instrucciones"></div>
        </section>
        <section class="localizador__mapa">
            <div id="mapa"></div>
        </section>
    </div>
    <a class="boton boton--secundario boton--ancho acciones-salida" href="${base}/mashup/dashboard"><ui:icono nombre="arrow-left"/>Volver</a>

    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"
            integrity="sha384-cxOPjt7s7Iz04uaHJceBmS+qpjv2JkIHNVcuOrM+YHwZOmJGBXI00mdUXEq65HTH"
            crossorigin="anonymous"></script>
    <script src="${base}/recursos/mashup/js/mapa.js"></script>
</ui:pantalla>
