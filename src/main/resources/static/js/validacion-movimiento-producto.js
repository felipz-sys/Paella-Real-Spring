// validacion_movimiento.js

document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.form');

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
    // Validación y cambio de placeholder según tipo de movimiento
    // ===========================
    const tipoMovimiento = document.getElementById('tipo_movimiento');
    const cantidad = document.getElementById('cantidad');

    if (tipoMovimiento && cantidad) {
        tipoMovimiento.addEventListener('change', () => {
            switch (tipoMovimiento.value) {
                case 'Entrada':
                    cantidad.placeholder = 'Cantidad de entrada';
                    break;
                case 'Salida':
                    cantidad.placeholder = 'Cantidad de salida';
                    break;
                default:
                    cantidad.placeholder = 'Cantidad';
            }
        });
    }

    // ===========================
    // Validación de fecha máxima hasta hoy
    // ===========================
    const fechaMovimiento = document.getElementById('fecha_movimiento');
    const hoy = new Date().toISOString().split('T')[0];

    if (fechaMovimiento) {
        fechaMovimiento.max = hoy;

        if (form) {
            form.addEventListener('submit', (e) => {
                if (fechaMovimiento.value > hoy) {
                    e.preventDefault();
                    alert("La fecha del movimiento no puede ser en el futuro.");
                    fechaMovimiento.focus();
                }
            });
        }
    }
});
