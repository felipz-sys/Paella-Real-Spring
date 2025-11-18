document.addEventListener('DOMContentLoaded', () => {
    // Selecciona el formulario
    const form = document.querySelector('.form');

    if (form) {
        // Evento al enviar el formulario
        form.addEventListener('submit', (e) => {
            if (!form.checkValidity()) {
                e.preventDefault(); // Evita que se envíe si hay errores
                alert("Revisa los campos: hay errores.");
            }
        });
    }
});
