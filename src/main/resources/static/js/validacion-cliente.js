// validacion_cliente.js
document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.form');
    if (!form) return;

    const fechaNacimiento = document.getElementById('fecha-nacimiento');
    const estadoInput = form.querySelector('input[list="estado-cliente"]');
    const mensajeFecha = document.createElement('p'); // Para mostrar mensaje debajo del input
    mensajeFecha.style.color = 'gray';
    mensajeFecha.style.fontSize = '0.9em';

    if (fechaNacimiento) {
        fechaNacimiento.parentNode.appendChild(mensajeFecha); // Agregar debajo del input
        const hoy = new Date().toISOString().split('T')[0]; // Formato YYYY-MM-DD
        fechaNacimiento.max = hoy;

        // Mostrar mensaje al seleccionar fecha
        fechaNacimiento.addEventListener('change', () => {
            if (fechaNacimiento.value) {
                mensajeFecha.textContent = "Esta es la fecha de nacimiento del cliente.";
            } else {
                mensajeFecha.textContent = "";
            }
        });
    }

    // Validación al enviar el formulario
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
                errores.push("El estado del cliente debe ser 'Activo' o 'Inactivo'.");
                estadoInput.focus();
            }
        }

        // Validación fecha de nacimiento
        if (fechaNacimiento && fechaNacimiento.value > hoy) {
            errores.push("La fecha de nacimiento no puede ser mayor a hoy.");
            fechaNacimiento.focus();
        }

        // Mostrar alert con todos los errores
        if (errores.length > 0) {
            e.preventDefault();
            alert(errores.join("\n"));
        }
    });
});
