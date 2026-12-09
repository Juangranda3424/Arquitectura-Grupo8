// Interacciones del Mashup (identidad Grupo 8):
//   1. Tema claro/oscuro: el <head> del layout lo aplica antes de pintar (localStorage y prefers-color-scheme); aquí se
//      conmuta y se recuerda.
//   2. Menú lateral en pantallas estrechas: el botón de la cabecera lo abre y lo cierra; el velo y Esc también lo cierran.
//   3. Evita el doble envío de formularios.
(function () {
    'use strict';

    var CLAVE_TEMA = 'eurekabank-tema';

    function temaActual() {
        return document.documentElement.getAttribute('data-theme') === 'oscuro' ? 'oscuro' : 'claro';
    }

    function actualizarBotones(tema) {
        document.querySelectorAll('[data-tema-toggle]').forEach(function (boton) {
            boton.setAttribute('aria-pressed', String(tema === 'oscuro'));
        });
    }

    function recordarTema(tema) {
        document.documentElement.setAttribute('data-theme', tema);
        try {
            window.localStorage.setItem(CLAVE_TEMA, tema);
        } catch (error) {
            // almacenamiento no disponible (modo privado): el tema vale solo para esta página
        }
        actualizarBotones(tema);
    }

    var botonesTema = document.querySelectorAll('[data-tema-toggle]');
    if (botonesTema.length > 0) {
        actualizarBotones(temaActual());
        botonesTema.forEach(function (boton) {
            boton.addEventListener('click', function () {
                recordarTema(temaActual() === 'oscuro' ? 'claro' : 'oscuro');
            });
        });
        if (window.matchMedia) {
            var consulta = window.matchMedia('(prefers-color-scheme: dark)');
            var seguir = function (oscuro) {
                var guardado;
                try {
                    guardado = window.localStorage.getItem(CLAVE_TEMA);
                } catch (error) {
                    guardado = null;
                }
                if (guardado !== 'claro' && guardado !== 'oscuro') {
                    document.documentElement.setAttribute('data-theme', oscuro ? 'oscuro' : 'claro');
                    actualizarBotones(temaActual());
                }
            };
            if (consulta.addEventListener) {
                consulta.addEventListener('change', function (evento) { seguir(evento.matches); });
            } else if (consulta.addListener) {
                consulta.addListener(function (evento) { seguir(evento.matches); });
            }
        }
    }

    var botonMenu = document.querySelector('[data-menu-toggle]');

    function cerrarMenu() {
        document.body.classList.remove('menu-abierto');
        if (botonMenu) {
            botonMenu.setAttribute('aria-expanded', 'false');
        }
    }

    if (botonMenu) {
        botonMenu.addEventListener('click', function () {
            var abierto = document.body.classList.toggle('menu-abierto');
            botonMenu.setAttribute('aria-expanded', String(abierto));
        });
    }

    document.querySelectorAll('[data-menu-cerrar]').forEach(function (velo) {
        velo.addEventListener('click', cerrarMenu);
    });

    document.addEventListener('keydown', function (evento) {
        if (evento.key === 'Escape' && document.body.classList.contains('menu-abierto')) {
            cerrarMenu();
        }
    });
})();

// Evita el doble envío de formularios.
document.addEventListener('submit', function (evento) {
    const formulario = evento.target;
    if (evento.defaultPrevented) {
        return; // formulario atendido por su propio script (no se envía al servidor)
    }
    if (formulario.dataset.enviando) {
        evento.preventDefault();
        return;
    }
    formulario.dataset.enviando = 'si';
    formulario.querySelectorAll('button[type="submit"]').forEach(function (boton) {
        boton.disabled = true;
    });
});

// Al volver con "Atrás" los botones deben quedar habilitados.
window.addEventListener('pageshow', function () {
    document.querySelectorAll('form').forEach(function (formulario) {
        delete formulario.dataset.enviando;
        formulario.querySelectorAll('button[type="submit"]').forEach(function (boton) {
            boton.disabled = false;
        });
    });
});
