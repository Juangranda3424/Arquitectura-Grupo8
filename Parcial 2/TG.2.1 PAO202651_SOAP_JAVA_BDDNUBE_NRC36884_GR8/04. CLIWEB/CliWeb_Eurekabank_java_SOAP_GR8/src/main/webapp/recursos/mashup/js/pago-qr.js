// Lee el QR y lleva a la pantalla de confirmación. Leer un código nunca paga.
(function () {
    const lector = document.getElementById('lector');
    const mensaje = document.getElementById('mensajeLector');

    function avisar(texto) {
        mensaje.textContent = texto;
        mensaje.hidden = false;
    }

    if (typeof Html5QrcodeScanner === 'undefined') {
        lector.hidden = true;
        avisar('No se pudo cargar el lector. Introduzca el código manualmente.');
        return;
    }

    const escaner = new Html5QrcodeScanner('lector', { fps: 10, qrbox: { width: 250, height: 250 } });
    let leido = false;

    escaner.render(function (contenido) {
        if (leido) {
            return;
        }
        if (!contenido.startsWith('EUREKABANK|PAY|')) {
            avisar('Código QR no válido');
            return;
        }
        leido = true;
        escaner.clear().finally(function () {
            window.location.href = lector.dataset.destino + '?token=' + encodeURIComponent(contenido);
        });
    }, function () {
        // Cuadros sin código: no es un error
    });
})();
