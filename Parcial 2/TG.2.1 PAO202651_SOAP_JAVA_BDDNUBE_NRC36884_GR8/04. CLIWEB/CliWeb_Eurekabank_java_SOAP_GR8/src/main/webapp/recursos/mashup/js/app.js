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
