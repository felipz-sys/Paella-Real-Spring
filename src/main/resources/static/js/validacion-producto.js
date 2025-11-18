// validacion_producto.js

document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.form');
    const fechaInput = document.getElementById('fecha-vencimiento');
    const hoy = new Date().toISOString().split('T')[0]; // Formato YYYY-MM-DD

    // ===========================
    // Validación general del formulario
    // ===========================
    if (form) {
        form.addEventListener('submit', (e) => {
            if (!form.checkValidity()) {
                e.preventDefault();
                alert("Revisa los campos: hay errores.");
            }
        });
    }

    // ===========================
    // Validación de fecha mínima (fecha de vencimiento >= hoy)
    // ===========================
    if (fechaInput) {
        fechaInput.min = hoy;

        if (form) {
            form.addEventListener('submit', (e) => {
                if (fechaInput.value < hoy) {
                    e.preventDefault();
                    alert("La fecha de vencimiento no puede ser anterior a hoy.");
                    fechaInput.focus();
                }
            });
        }
    }
});
