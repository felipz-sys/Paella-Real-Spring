document.addEventListener('DOMContentLoaded', () => {
    const form = document.querySelector('.form');
    if (!form) return;

    const fechaNacimiento = document.getElementById('fecha-nacimiento');
    const correoInput = document.querySelector('input[name="correo_clien"]'); 
    
    // Asumiendo que el campo 'estado_clien' es un <select> y no un <input list> como en el código original.
    const estadoSelect = form.querySelector('select[name="estado_clien"]'); 

    const mensajeFecha = document.createElement('p');
    mensajeFecha.style.color = 'gray';
    mensajeFecha.style.fontSize = '0.9em';

    const hoy = new Date().toISOString().split('T')[0]; // Fecha de hoy en formato YYYY-MM-DD

    if (fechaNacimiento) {
        fechaNacimiento.parentNode.appendChild(mensajeFecha);
        // Establecer máximo para la validación de navegador (redundante si Thymeleaf funcionó)
        if (!fechaNacimiento.max) {
             fechaNacimiento.max = hoy;
        }

        // Mostrar mensaje y validar en tiempo real
        fechaNacimiento.addEventListener('change', () => {
            const fechaSeleccionada = new Date(fechaNacimiento.value);
            const hoyComparacion = new Date();
            hoyComparacion.setHours(0, 0, 0, 0); 

            if (fechaSeleccionada > hoyComparacion) {
                mensajeFecha.textContent = "❌ La fecha de nacimiento no puede ser futura.";
                mensajeFecha.style.color = 'red';
                fechaNacimiento.setCustomValidity('Fecha futura no permitida');
            } else if (fechaNacimiento.value) {
                mensajeFecha.textContent = "Esta es la fecha de nacimiento del cliente.";
                mensajeFecha.style.color = 'gray';
                fechaNacimiento.setCustomValidity('');
            } else {
                mensajeFecha.textContent = "";
                fechaNacimiento.setCustomValidity('');
            }
        });
    }

    // Validación al enviar el formulario
    form.addEventListener('submit', (e) => {
        let errores = [];

        // 1. Validación Correo: No iniciar con números o símbolos si es Gmail
        if (correoInput && correoInput.value) {
            const correo = correoInput.value.trim();
            const regexNoNumericoSimboloInicio = /^[a-zA-Z]/;
            const correoLower = correo.toLowerCase(); 

            if (correoLower.endsWith('@gmail.com')) {
                 const partes = correo.split('@');
                 const usuario = partes[0];
                 
                 if (!regexNoNumericoSimboloInicio.test(usuario)) {
                    errores.push("El usuario de Gmail no puede iniciar con números o símbolos (solo letras).");
                    correoInput.focus();
                 }
            }
        }
        
        // 2. Validación de Fecha de Nacimiento
        if (fechaNacimiento && fechaNacimiento.value && fechaNacimiento.value > hoy) {
             errores.push("La fecha de nacimiento no puede ser posterior al día de hoy.");
             fechaNacimiento.focus();
        }

        // 3. Validación de Estado (si se usa un <select>, la validación 'required' ya ayuda)
        if (estadoSelect && estadoSelect.value === "") {
             errores.push("Debe seleccionar el estado del cliente.");
        }


        // 4. Mostrar alert con todos los errores
        if (errores.length > 0) {
            e.preventDefault();
            alert("Errores de Validación:\n" + errores.join("\n"));
        }
    });
});