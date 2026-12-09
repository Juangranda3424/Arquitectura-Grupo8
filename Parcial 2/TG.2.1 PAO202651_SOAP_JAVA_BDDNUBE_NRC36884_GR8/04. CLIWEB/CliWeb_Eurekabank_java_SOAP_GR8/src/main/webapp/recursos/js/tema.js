// Tema claro/oscuro y menú lateral en pantallas estrechas (compartido por las pantallas SOA y Mashup).
// El tema inicial ya viene escrito en <html data-tema> por el servidor y lo confirma el script en línea de
// WEB-INF/tags/pantalla.tag antes del primer pintado; aquí solo se cambia y se recuerda en localStorage.
(function () {
    'use strict';

    var CLAVE = 'eurekabank-tema';
    var raiz = document.documentElement;

    function temaActual() {
        return raiz.getAttribute('data-tema') === 'claro' ? 'claro' : 'oscuro';
    }

    function aplicar(tema, recordar) {
        raiz.setAttribute('data-tema', tema);
        document.querySelectorAll('[data-tema-toggle]').forEach(function (boton) {
            var aOscuro = tema === 'claro';
            var etiqueta = aOscuro ? 'Activar modo oscuro' : 'Activar modo claro';
            boton.setAttribute('aria-pressed', String(!aOscuro));
            boton.setAttribute('aria-label', etiqueta);
            boton.setAttribute('title', etiqueta);
            var sol = boton.querySelector('[data-tema-icono="sol"]');
            var luna = boton.querySelector('[data-tema-icono="luna"]');
            if (sol) {
                sol.hidden = !aOscuro;
            }
            if (luna) {
                luna.hidden = aOscuro;
            }
        });
        if (recordar) {
            try {
                localStorage.setItem(CLAVE, tema);
            } catch (e) {
                // sin localStorage el tema solo dura esta página
            }
        }
    }

    document.querySelectorAll('[data-tema-toggle]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            aplicar(temaActual() === 'oscuro' ? 'claro' : 'oscuro', true);
        });
    });

    // El sistema operativo puede cambiar de modo con la página abierta: solo se sigue si el usuario no eligió.
    if (window.matchMedia) {
        var consulta = window.matchMedia('(prefers-color-scheme: light)');
        var seguirSistema = function (evento) {
            var elegido = null;
            try {
                elegido = localStorage.getItem(CLAVE);
            } catch (e) {
                elegido = null;
            }
            if (!elegido) {
                aplicar(evento.matches ? 'claro' : 'oscuro', false);
            }
        };
        if (consulta.addEventListener) {
            consulta.addEventListener('change', seguirSistema);
        }
    }

    aplicar(temaActual(), false);

    // ---- Menú lateral como cajón bajo 900 px ----

    function cerrarMenu() {
        document.body.classList.remove('menu-abierto');
    }

    document.querySelectorAll('[data-menu-toggle]').forEach(function (boton) {
        boton.addEventListener('click', function () {
            document.body.classList.toggle('menu-abierto');
        });
    });

    document.querySelectorAll('[data-menu-cerrar]').forEach(function (elemento) {
        elemento.addEventListener('click', cerrarMenu);
    });

    document.querySelectorAll('.barra-lateral a').forEach(function (enlace) {
        enlace.addEventListener('click', cerrarMenu);
    });

    document.addEventListener('keydown', function (evento) {
        if (evento.key === 'Escape') {
            cerrarMenu();
        }
    });
})();
