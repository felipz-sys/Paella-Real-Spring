// validacion_proveedor.js

document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.form');
    if (!form) return;

    const estadoInput = form.querySelector('input[list="estado-proveedor"]');
    const fechaNacimiento = document.getElementById('fecha-nacimiento');
    const hoy = new Date().toISOString().split('T')[0]; // Formato YYYY-MM-DD

    // ===========================
    // Validación general y específica al enviar el formulario
    // ===========================
    form.addEventListener('submit', (e) => {
        let errores = [];

        // Validación HTML5
        if (!form.checkValidity()) {
            errores.push("Hay campos incompletos o inválidos.");
        }

        // Validación estado
        if (estadoInput) {
            const estado = estadoInput.value.trim();
            const valoresValidos = ['Activo', 'Inactivo'];
            if (!valoresValidos.includes(estado)) {
                errores.push("El estado del proveedor debe ser 'Activo' o 'Inactivo'.");
                estadoInput.focus();
            }
        }

        // Validación fecha de nacimiento
        if (fechaNacimiento && fechaNacimiento.value > hoy) {
            errores.push("La fecha de nacimiento no puede ser mayor a hoy.");
            fechaNacimiento.focus();
        }

        // Mostrar errores si existen
        if (errores.length > 0) {
            e.preventDefault();
            alert(errores.join("\n"));
        }
    });

    // ===========================
    // Limitar fecha máxima de nacimiento a hoy
    // ===========================
    if (fechaNacimiento) {
        fechaNacimiento.max = hoy;
    }
});
