/* Modo claro u oscuro compartido por las pantallas del cliente web (clásicas y Mashup).
   El tema se fija antes de pintar con el script del <head> de WEB-INF/tags/pantalla.tag y de
   WEB-INF/tags/mashup/pantalla.tag: así no hay destello del tema equivocado. Este archivo solo alterna el tema
   cuando se pulsa un botón [data-tema-boton] y lo guarda en localStorage (clave «eurekabank-tema»).
   Sin preferencia guardada se sigue la del sistema operativo (prefers-color-scheme). */
(function () {
    'use strict';

    var CLAVE = 'eurekabank-tema';
    var raiz = document.documentElement;

    function actual() {
        return raiz.getAttribute('data-tema') === 'oscuro' ? 'oscuro' : 'claro';
    }

    function rotular(tema) {
        var oscuro = tema === 'oscuro';
        document.querySelectorAll('[data-tema-boton]').forEach(function (boton) {
            boton.setAttribute('aria-pressed', String(oscuro));
            boton.setAttribute('aria-label', oscuro ? 'Cambiar al modo claro' : 'Cambiar al modo oscuro');
            boton.setAttribute('title', oscuro ? 'Cambiar al modo claro' : 'Cambiar al modo oscuro');
        });
    }

    function aplicar(tema) {
        raiz.setAttribute('data-tema', tema);
        rotular(tema);
    }

    function guardar(tema) {
        try {
            window.localStorage.setItem(CLAVE, tema);
        } catch (e) {
            // Navegación privada o almacenamiento bloqueado: el tema vale solo para esta página.
        }
    }

    document.addEventListener('click', function (evento) {
        var boton = evento.target.closest ? evento.target.closest('[data-tema-boton]') : null;
        if (!boton) {
            return;
        }
        evento.preventDefault();
        var siguiente = actual() === 'oscuro' ? 'claro' : 'oscuro';
        aplicar(siguiente);
        guardar(siguiente);
    });

    aplicar(actual());

    // Mientras el usuario no elija, el tema acompaña al del sistema.
    var consulta = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : null;
    if (consulta) {
        var alCambiar = function (evento) {
            var elegido = null;
            try {
                elegido = window.localStorage.getItem(CLAVE);
            } catch (e) {
                elegido = null;
            }
            if (!elegido) {
                aplicar(evento.matches ? 'oscuro' : 'claro');
            }
        };
        if (consulta.addEventListener) {
            consulta.addEventListener('change', alCambiar);
        } else if (consulta.addListener) {
            consulta.addListener(alCambiar);
        }
    }
})();
