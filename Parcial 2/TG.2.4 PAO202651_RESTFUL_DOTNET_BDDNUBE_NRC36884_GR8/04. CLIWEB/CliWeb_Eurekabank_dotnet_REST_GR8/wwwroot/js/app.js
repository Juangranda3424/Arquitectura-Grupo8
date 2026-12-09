// Interacciones del cliente web (identidad Grupo 8). Tres bloques independientes:
//   1. Tema claro/oscuro: se aplica antes de pintar desde el script del <head> (vista/_Layout.cshtml); aquí se conmuta y se
//      recuerda en localStorage. Sin preferencia guardada se sigue prefers-color-scheme.
//   2. Menú lateral en pantallas estrechas: el botón de la cabecera lo abre y lo cierra; el velo y Esc también lo cierran.
//   3. Formularios: mientras hay una petición en curso se deshabilitan los controles y se muestra el indicador (el CSS
//      oculta el mensaje y los resultados anteriores). Se deshabilita después del envío (setTimeout) porque un campo
//      deshabilitado no viaja en el formulario.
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

    function ocupar(contenedor, ocupado) {
        contenedor.classList.toggle('ocupado', ocupado);
        contenedor.querySelectorAll('input, select, button, a.boton').forEach(function (control) {
            if (control.tagName === 'A') {
                control.setAttribute('aria-disabled', String(ocupado));
            } else {
                control.disabled = ocupado;
            }
        });
    }

    document.querySelectorAll('form[data-ocupable]').forEach(function (formulario) {
        formulario.addEventListener('submit', function () {
            setTimeout(function () { ocupar(formulario.closest('.columna'), true); }, 0);
        });
    });

    // Al volver con «Atrás» el navegador puede restaurar la página en estado ocupado.
    window.addEventListener('pageshow', function (e) {
        if (e.persisted) {
            document.querySelectorAll('.columna.ocupado').forEach(function (c) { ocupar(c, false); });
        }
    });

    // Enlaces de acción: evita el doble clic mientras carga la siguiente pantalla.
    document.querySelectorAll('a.boton').forEach(function (enlace) {
        enlace.addEventListener('click', function (e) {
            if (enlace.getAttribute('aria-disabled') === 'true') {
                e.preventDefault();
                return;
            }
            if (e.ctrlKey || e.metaKey || e.shiftKey || e.altKey) {
                return; // abre en otra pestaña: esta página sigue activa
            }
            setTimeout(function () { ocupar(enlace.closest('.columna'), true); }, 0);
        });
    });

    // Menú lateral (pantallas estrechas)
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

    // Esc: cierra el menú lateral; si no estaba abierto, equivale a «Cancelar» (el enlace marcado con data-cancelar).
    document.addEventListener('keydown', function (e) {
        if (e.key !== 'Escape') {
            return;
        }
        if (document.body.classList.contains('menu-abierto')) {
            cerrarMenu();
            return;
        }
        var cancelar = document.querySelector('a[data-cancelar]');
        if (cancelar && cancelar.getAttribute('aria-disabled') !== 'true') {
            cancelar.click();
        }
    });
})();
