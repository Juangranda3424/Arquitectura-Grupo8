// Mashup de agencias en el móvil: datos propios + OpenStreetMap + geolocalización + OSRM. Es el mapa.js del Mashup web,
// con una sola diferencia: las agencias no se piden por HTTP; la app las entrega con EurekaMapa.cargarAgencias(lista),
// de modo que esta página nunca conoce credenciales ni llama al servidor de EurekaBank.
// Todo texto externo se inserta con textContent, nunca como HTML.
(function () {
    const OSRM = 'https://router.project-osrm.org/route/v1/driving/';
    const MANIOBRAS = {
        'depart': 'Salga', 'arrive': 'Llegada', 'turn': 'Gire', 'new name': 'Continúe',
        'continue': 'Continúe', 'merge': 'Incorpórese', 'on ramp': 'Tome el acceso',
        'off ramp': 'Tome la salida', 'fork': 'En la bifurcación siga', 'end of road': 'Al final de la vía gire',
        'roundabout': 'En la rotonda siga', 'rotary': 'En la rotonda siga', 'roundabout turn': 'En la rotonda gire'
    };
    const SENTIDOS = {
        'left': 'a la izquierda', 'right': 'a la derecha', 'straight': 'recto',
        'slight left': 'ligeramente a la izquierda', 'slight right': 'ligeramente a la derecha',
        'sharp left': 'cerradamente a la izquierda', 'sharp right': 'cerradamente a la derecha',
        'uturn': 'en U'
    };

    const $ = id => document.getElementById(id);

    if (typeof L === 'undefined') {
        $('estadoUbicacion').textContent = 'No se pudo cargar el mapa. Revise su conexión a internet.';
        return;
    }

    // Quito solo como vista inicial: no es la ubicación del cliente
    const mapa = L.map('mapa').setView([-0.180653, -78.467834], 12);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; OpenStreetMap contributors'
    }).addTo(mapa);

    let agencias = [];
    let origen = null;
    let marcadorOrigen = null;
    let marcando = false;
    let rutas = [];
    let linea = null;
    let consulta = 0;

    function crear(etiqueta, texto, clase) {
        const elemento = document.createElement(etiqueta);
        if (texto !== undefined) {
            elemento.textContent = texto;
        }
        if (clase) {
            elemento.className = clase;
        }
        return elemento;
    }

    function avisar(texto) {
        const mensaje = $('mensajeRutas');
        mensaje.textContent = texto;
        mensaje.hidden = !texto;
    }

    function limpiarRutas() {
        consulta++; // descarta respuestas de consultas anteriores
        rutas = [];
        if (linea) {
            mapa.removeLayer(linea);
            linea = null;
        }
        $('rutas').replaceChildren();
        $('instrucciones').replaceChildren();
        avisar('');
    }

    // ---------- 1. Ubicación del cliente ----------

    function fijarOrigen(latitud, longitud, descripcion) {
        limpiarRutas();
        origen = [latitud, longitud];
        if (marcadorOrigen) {
            mapa.removeLayer(marcadorOrigen);
        }
        marcadorOrigen = L.circleMarker(origen, { radius: 10, color: '#B91C1C', fillOpacity: 0.8 })
            .addTo(mapa)
            .bindPopup('Mi ubicación');
        mapa.setView(origen, 14);
        $('estadoUbicacion').textContent = descripcion;
    }

    function activarMarcado(texto, abrirManual) {
        marcando = true;
        if (abrirManual) {
            $('manual').open = true; // ofrece la alternativa de escribir las coordenadas
        }
        $('estadoUbicacion').textContent = texto;
    }

    $('btnUbicacion').addEventListener('click', function () {
        const alternativa = ' Haga clic en el mapa o escriba las coordenadas.';
        if (!navigator.geolocation) {
            activarMarcado('El navegador no permite geolocalización.' + alternativa, true);
            return;
        }
        $('estadoUbicacion').textContent = 'Obteniendo ubicación…';
        navigator.geolocation.getCurrentPosition(
            posicion => {
                marcando = false;
                fijarOrigen(posicion.coords.latitude, posicion.coords.longitude, 'Ubicación obtenida del navegador.');
            },
            error => {
                const motivos = {
                    1: 'No autorizó el acceso a su ubicación.',
                    2: 'No se pudo determinar la ubicación.',
                    3: 'Se agotó el tiempo para obtener la ubicación.'
                };
                activarMarcado((motivos[error.code] || 'No se obtuvo la ubicación.') + alternativa, true);
            },
            { enableHighAccuracy: true, timeout: 15000, maximumAge: 0 });
    });

    $('btnMarcar').addEventListener('click', () => activarMarcado('Haga clic en el mapa para indicar su ubicación.'));

    mapa.on('click', function (evento) {
        if (!marcando) {
            return;
        }
        marcando = false;
        fijarOrigen(evento.latlng.lat, evento.latlng.lng, 'Ubicación marcada en el mapa.');
    });

    $('formCoordenadas').addEventListener('submit', function (evento) {
        evento.preventDefault();
        const partes = $('coordenadas').value.split(',').map(p => p.trim());
        const latitud = Number(partes[0]);
        const longitud = Number(partes[1]);
        if (partes.length !== 2 || !partes[0] || !partes[1]
                || !(Math.abs(latitud) <= 90) || !(Math.abs(longitud) <= 180)) {
            $('estadoUbicacion').textContent = 'Escriba las coordenadas así: -0.2910, -78.4770';
            return;
        }
        marcando = false;
        fijarOrigen(latitud, longitud, 'Ubicación ingresada manualmente.');
    });

    // ---------- 2. Agencias ----------

    function agenciaElegida() {
        return agencias.find(a => String(a.id) === $('agencia').value);
    }

    function mostrarAgencia() {
        limpiarRutas();
        const contenedor = $('datosAgencia');
        contenedor.replaceChildren();
        const agencia = agenciaElegida();
        if (!agencia) {
            return;
        }
        [
            agencia.nombre,
            agencia.direccion + ', ' + agencia.ciudad + ' (' + agencia.provincia + ')',
            'Teléfono: ' + (agencia.telefono || 'No disponible'),
            'Horario: ' + (agencia.horario || 'No disponible'),
            'Servicios: ' + (agencia.servicios || 'No disponibles')
        ].forEach(texto => contenedor.appendChild(crear('p', texto)));
        agencia.marcador.openPopup();
        mapa.setView([Number(agencia.latitud), Number(agencia.longitud)], 14);
    }

    $('agencia').addEventListener('change', mostrarAgencia);

    function limpiarAgencias() {
        agencias.forEach(agencia => mapa.removeLayer(agencia.marcador));
        agencias = [];
        const lista = $('agencia');
        while (lista.options.length > 1) {
            lista.remove(1); // deja solo «Seleccione una agencia»
        }
        $('datosAgencia').replaceChildren();
    }

    // La app llama a esta función con las agencias en JSON, ya filtradas por el servidor
    function cargarAgencias(lista) {
        limpiarAgencias();
        try {
            agencias = lista;
            agencias.forEach(agencia => {
                const opcion = crear('option', agencia.nombre + ' - ' + agencia.ciudad);
                opcion.value = agencia.id;
                $('agencia').appendChild(opcion);

                const globo = crear('div');
                globo.append(crear('strong', agencia.nombre), crear('br'), crear('span', agencia.direccion));
                agencia.marcador = L.marker([Number(agencia.latitud), Number(agencia.longitud)])
                    .addTo(mapa)
                    .bindPopup(globo)
                    .on('click', () => {
                        $('agencia').value = String(agencia.id);
                        mostrarAgencia();
                    });
            });
        } catch (error) {
            console.error(error);
            errorAgencias('No fue posible cargar las agencias. Vuelva a abrir la pantalla.');
        }
    }

    function errorAgencias(texto) {
        $('datosAgencia').replaceChildren(crear('p', texto, 'mensaje mensaje--error'));
    }

    window.EurekaMapa = { cargarAgencias: cargarAgencias, errorAgencias: errorAgencias };

    // ---------- 3. Rutas ----------

    function indiceMejor() {
        const criterio = $('criterio').value; // 'duration' o 'distance'
        return rutas.reduce((mejor, ruta, i) => ruta[criterio] < rutas[mejor][criterio] ? i : mejor, 0);
    }

    function resumen(ruta) {
        return (ruta.distance / 1000).toFixed(2) + ' km, ' + Math.round(ruta.duration / 60) + ' minutos';
    }

    function elegirRuta(indice) {
        const ruta = rutas[indice];
        if (linea) {
            mapa.removeLayer(linea);
        }
        linea = L.geoJSON(ruta.geometry, { style: { color: '#264C73', weight: 6, opacity: 0.85 } }).addTo(mapa);
        mapa.fitBounds(linea.getBounds(), { padding: [30, 30] });
        Array.from($('rutas').children).forEach((tarjeta, i) => {
            tarjeta.className = i === indice ? 'ruta ruta--elegida' : 'ruta';
        });
        mostrarInstrucciones(ruta);
    }

    function mostrarInstrucciones(ruta) {
        const lista = crear('ol');
        ruta.legs.forEach(tramo => tramo.steps.forEach(paso => {
            const tipo = paso.maneuver.type;
            const sentido = tipo === 'depart' || tipo === 'arrive' ? '' : SENTIDOS[paso.maneuver.modifier] || '';
            const texto = [MANIOBRAS[tipo] || 'Continúe', sentido, paso.name ? 'por ' + paso.name : '']
                .filter(Boolean).join(' ');
            lista.appendChild(crear('li', texto + ' (' + (paso.distance / 1000).toFixed(2) + ' km)'));
        }));
        $('instrucciones').replaceChildren(crear('h2', 'Instrucciones del recorrido'), lista);
    }

    function listarRutas() {
        const mejor = indiceMejor();
        const nombreCriterio = $('criterio').value === 'duration' ? 'más rápida' : 'más corta';
        $('rutas').replaceChildren(...rutas.map((ruta, i) => {
            const tarjeta = crear('div', undefined, 'ruta');
            const titulo = 'Ruta ' + (i + 1) + (i === mejor ? ' (' + nombreCriterio + ')' : '');
            const boton = crear('button', 'Ver esta ruta', 'boton boton--secundario');
            boton.type = 'button';
            boton.addEventListener('click', () => elegirRuta(i));
            tarjeta.append(crear('p', titulo), crear('p', resumen(ruta)), boton);
            return tarjeta;
        }));
        elegirRuta(mejor);
    }

    async function calcularRutas() {
        const agencia = agenciaElegida();
        limpiarRutas();
        if (!origen) {
            avisar('Primero indique su ubicación.');
            return;
        }
        if (!agencia) {
            avisar('Seleccione una agencia.');
            return;
        }
        const actual = consulta;
        // OSRM recibe longitud,latitud (al revés que Leaflet)
        const url = OSRM + origen[1] + ',' + origen[0] + ';' + agencia.longitud + ',' + agencia.latitud
            + '?alternatives=true&overview=full&geometries=geojson&steps=true';
        $('btnRutas').disabled = true;
        avisar('Calculando rutas…');
        try {
            // AbortSignal.timeout no existe en WebView antiguos: sin él la consulta no tiene límite propio
            const senal = typeof AbortSignal !== 'undefined' && AbortSignal.timeout ? AbortSignal.timeout(15000) : undefined;
            const respuesta = await fetch(url, { signal: senal });
            if (!respuesta.ok) {
                throw new Error('OSRM respondió ' + respuesta.status);
            }
            const datos = await respuesta.json();
            if (datos.code !== 'Ok' || !datos.routes || datos.routes.length === 0) {
                throw new Error('Sin rutas');
            }
            if (actual !== consulta) {
                return; // el usuario cambió de origen o agencia mientras esperaba
            }
            rutas = datos.routes;
            avisar(rutas.length === 1 ? 'El servicio solo encontró una ruta para este recorrido.' : '');
            listarRutas();
        } catch (error) {
            console.error(error.message); // sin coordenadas en el registro
            if (actual === consulta) {
                avisar('No fue posible calcular las rutas. Verifique la conexión e inténtelo nuevamente.');
            }
        } finally {
            $('btnRutas').disabled = false;
        }
    }

    $('btnRutas').addEventListener('click', calcularRutas);
    $('criterio').addEventListener('change', () => {
        if (rutas.length > 0) {
            listarRutas();
        }
    });

})();
