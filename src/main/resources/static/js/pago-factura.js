/* 
=========================================
JavaScript - Página de Pago/Factura
Integrado con Backend Real
Solo 3 métodos: Efectivo, Nequi, Tarjeta
=========================================
*/

// Variables globales
let idPedidoActual = null;
let itemsCarrito = [];
let totalCarrito = 0;

// ========== INICIALIZACIÓN ==========
document.addEventListener('DOMContentLoaded', function() {
    // Obtener ID del pedido de la URL
    const urlParams = new URLSearchParams(window.location.search);
    idPedidoActual = urlParams.get('idPedido');

    console.log('🔵 Página de pago - ID Pedido:', idPedidoActual);

    if (!idPedidoActual) {
        alert('Error: No se encontró el ID del pedido');
        window.location.href = '/usuario/pedido/crear';
        return;
    }

    // Establecer ID del pedido en campo oculto
    document.getElementById('id_pedido').value = idPedidoActual;

    // Cargar datos del carrito desde el backend
    cargarDatosCarrito();

    // Configurar el formulario
    configurarFormulario();

    // Establecer fechas y horas
    establecerFechasHoras();
});

// ========== CONFIGURAR FORMULARIO ==========
function configurarFormulario() {
    const form = document.getElementById('formPago');

    if (form) {
        form.addEventListener('submit', procesarPago);
        console.log('✅ Formulario configurado');
    }
}

// ========== CARGAR DATOS DEL CARRITO DESDE BACKEND ==========
async function cargarDatosCarrito() {
    try {
        console.log('🔵 Cargando datos del carrito...');

        const response = await fetch(`/usuario/carrito/items?idPedido=${idPedidoActual}`);

        if (!response.ok) {
            throw new Error('Error al cargar el carrito');
        }

        itemsCarrito = await response.json();
        console.log('✅ Items cargados:', itemsCarrito);

        // Cargar resumen del pedido
        cargarResumenPedido();

    } catch (error) {
        console.error('❌ Error al cargar datos del carrito:', error);
        alert('Error al cargar los datos del carrito');
        window.location.href = `/usuario/carrito?idPedido=${idPedidoActual}`;
    }
}

// ========== CARGAR RESUMEN DEL PEDIDO ==========
function cargarResumenPedido() {
    const resumenItems = document.getElementById('resumenItems');
    const subtotalElement = document.getElementById('subtotalPedido');
    const totalElement = document.getElementById('totalFinal');
    const costoDomicilioElement = document.getElementById('costoDomicilio');

    if (!resumenItems) {
        console.error('❌ No se encontró el contenedor de resumen');
        return;
    }

    // Limpiar contenido
    resumenItems.innerHTML = '';

    // Calcular subtotal
    totalCarrito = itemsCarrito.reduce((sum, item) =>
        sum + parseFloat(item.subtotal_detalle_pedi_menu || 0), 0
    );

    console.log('💰 Subtotal calculado:', totalCarrito);

    // Renderizar items
    itemsCarrito.forEach(item => {
        const itemHTML = `
            <div class="resumen-item">
                <div class="item-info">
                    <span class="item-cantidad">${item.cant_detalle_pedi_menu}x</span>
                    <span class="item-nombre">${item.nom_menu}</span>
                </div>
                <span class="item-precio">${formatearPrecio(item.subtotal_detalle_pedi_menu)}</span>
            </div>
        `;
        resumenItems.innerHTML += itemHTML;
    });

    // Obtener costo de domicilio (si existe en el elemento)
    let costoDomicilio = 0;
    if (costoDomicilioElement) {
        const textoDomicilio = costoDomicilioElement.textContent.replace(/[^0-9]/g, '');
        costoDomicilio = parseInt(textoDomicilio) || 5000;
    }

    // Calcular total final
    const totalFinal = totalCarrito + costoDomicilio;

    // Actualizar totales en la UI
    if (subtotalElement) subtotalElement.textContent = formatearPrecio(totalCarrito);
    if (totalElement) totalElement.textContent = formatearPrecio(totalFinal);

    // Actualizar campos ocultos
    document.getElementById('total_pedido').value = totalFinal;
    document.getElementById('monto_pago').value = totalFinal;

    console.log('✅ Resumen de pedido cargado - Total:', totalFinal);
}

// ========== ESTABLECER FECHAS Y HORAS ACTUALES ==========
function establecerFechasHoras() {
    const ahora = new Date();
    const fecha = ahora.toISOString().split('T')[0];
    const hora = ahora.toTimeString().split(' ')[0];

    console.log('📅 Fecha y hora establecidas:', fecha, hora);
}

// ========== MOSTRAR CAMPOS SEGÚN MÉTODO DE PAGO ==========
function mostrarCamposPago(metodo) {
    const container = document.getElementById('campos-pago-especificos');
    if (!container) return;

    container.innerHTML = '';

    console.log('💳 Método de pago seleccionado:', metodo);

    let camposHTML = '';

    switch (metodo) {
        case 'efectivo': // ID 1
            camposHTML = `
                <div class="grupo-campos">
                    <div class="alerta-info">
                        <i class='bx bx-info-circle'></i>
                        <div>
                            <strong>Pago Contraentrega</strong>
                            <p>Pagarás en efectivo cuando recibas tu pedido. Por favor, ten el monto exacto.</p>
                        </div>
                    </div>
                </div>
            `;
            break;

        case 'nequi': // ID 2
            camposHTML = `
                <div class="grupo-campos">
                    <h3 class="titulo-seccion">
                        <i class='bx bx-mobile-alt'></i> Datos de Nequi
                    </h3>
                    
                    <div class="alerta-info">
                        <i class='bx bx-info-circle'></i>
                        <div>
                            <strong>Información de Pago</strong>
                            <p>Realiza la transferencia a: <strong>+57 300 123 4567</strong></p>
                            <p>Nombre: <strong>La Paella Real</strong></p>
                        </div>
                    </div>
                    
                    <div class="campo-form">
                        <label for="nequi_telefono">
                            <i class='bx bx-phone'></i> Tu Número de Nequi
                        </label>
                        <input type="tel" id="nequi_telefono" name="nequi_telefono" 
                               placeholder="Ej: 3001234567" maxlength="10"
                               pattern="[0-9]{10}">
                        <small>Ingresa tu número de 10 dígitos</small>
                    </div>
                    
                    <div class="campo-form">
                        <label for="nequi_referencia">
                            <i class='bx bx-hash'></i> Número de Referencia
                        </label>
                        <input type="text" id="nequi_referencia" name="nequi_referencia" 
                               placeholder="Código de confirmación de la transferencia">
                        <small>Ingresa el código que recibiste al hacer la transferencia</small>
                    </div>
                </div>
            `;
            break;

        case 'tarjeta': // ID 3
            camposHTML = `
                <div class="grupo-campos">
                    <h3 class="titulo-seccion">
                        <i class='bx bx-credit-card'></i> Datos de la Tarjeta
                    </h3>
                    
                    <div class="campo-form">
                        <label for="tarjeta_numero">
                            <i class='bx bx-credit-card'></i> Número de Tarjeta
                        </label>
                        <input type="text" id="tarjeta_numero" name="tarjeta_numero" 
                               placeholder="1234 5678 9012 3456"
                               maxlength="19" oninput="formatearTarjeta(this)">
                    </div>
                    
                    <div class="campo-form">
                        <label for="tarjeta_nombre">
                            <i class='bx bx-user'></i> Nombre del Titular
                        </label>
                        <input type="text" id="tarjeta_nombre" name="tarjeta_nombre" 
                               placeholder="Como aparece en la tarjeta"
                               style="text-transform: uppercase;">
                    </div>
                    
                    <div class="campos-inline">
                        <div class="campo-form">
                            <label for="tarjeta_vencimiento">
                                <i class='bx bx-calendar'></i> Vencimiento
                            </label>
                            <input type="text" id="tarjeta_vencimiento" name="tarjeta_vencimiento" 
                                   placeholder="MM/AA" maxlength="5"
                                   oninput="formatearVencimiento(this)">
                        </div>
                        
                        <div class="campo-form">
                            <label for="tarjeta_cvv">
                                <i class='bx bx-lock-alt'></i> CVV
                            </label>
                            <input type="password" id="tarjeta_cvv" name="tarjeta_cvv" 
                                   placeholder="123" maxlength="4"
                                   pattern="[0-9]{3,4}">
                        </div>
                    </div>
                    
                    <div class="alerta-seguridad">
                        <i class='bx bx-shield-quarter'></i>
                        <span>Tus datos están protegidos con encriptación SSL</span>
                    </div>
                </div>
            `;
            break;
    }

    container.innerHTML = camposHTML;
}

// ========== FORMATEAR NÚMERO DE TARJETA ==========
function formatearTarjeta(input) {
    let valor = input.value.replace(/\s/g, '');
    let formatead = valor.match(/.{1,4}/g);
    input.value = formatead ? formatead.join(' ') : valor;
}

// ========== FORMATEAR FECHA DE VENCIMIENTO ==========
function formatearVencimiento(input) {
    let valor = input.value.replace(/\D/g, '');
    if (valor.length >= 2) {
        input.value = valor.slice(0, 2) + '/' + valor.slice(2, 4);
    } else {
        input.value = valor;
    }
}

// ========== VALIDAR CAMPOS SEGÚN MÉTODO DE PAGO ==========
function validarCamposPago(metodoPago) {
    if (metodoPago === '2') { // Nequi
        const telefono = document.getElementById('nequi_telefono');
        const referencia = document.getElementById('nequi_referencia');

        if (telefono && telefono.value && telefono.value.length !== 10) {
            alert('⚠️ El número de teléfono debe tener 10 dígitos');
            telefono.focus();
            return false;
        }

        if (referencia && referencia.value && referencia.value.trim().length < 4) {
            alert('⚠️ Ingresa un número de referencia válido');
            referencia.focus();
            return false;
        }
    } else if (metodoPago === '3') { // Tarjeta
        const numero = document.getElementById('tarjeta_numero');
        const nombre = document.getElementById('tarjeta_nombre');
        const vencimiento = document.getElementById('tarjeta_vencimiento');
        const cvv = document.getElementById('tarjeta_cvv');

        if (!numero || numero.value.replace(/\s/g, '').length < 15) {
            alert('⚠️ Ingresa un número de tarjeta válido');
            if (numero) numero.focus();
            return false;
        }

        if (!nombre || nombre.value.trim().length < 3) {
            alert('⚠️ Ingresa el nombre del titular de la tarjeta');
            if (nombre) nombre.focus();
            return false;
        }

        if (!vencimiento || !vencimiento.value.match(/^\d{2}\/\d{2}$/)) {
            alert('⚠️ Ingresa una fecha de vencimiento válida (MM/AA)');
            if (vencimiento) vencimiento.focus();
            return false;
        }

        // Validar que no esté vencida
        const [mes, anio] = vencimiento.value.split('/');
        const fechaVenc = new Date(2000 + parseInt(anio), parseInt(mes) - 1);
        if (fechaVenc < new Date()) {
            alert('⚠️ La tarjeta está vencida');
            vencimiento.focus();
            return false;
        }

        if (!cvv || cvv.value.length < 3) {
            alert('⚠️ Ingresa el CVV de tu tarjeta (3 o 4 dígitos)');
            if (cvv) cvv.focus();
            return false;
        }
    }

    return true;
}

// ========== PROCESAR PAGO ==========
async function procesarPago(event) {
    event.preventDefault();

    const form = event.target;
    const formData = new FormData(form);

    // Validar método de pago
    const metodoPago = formData.get('id_met_pago_fk');
    if (!metodoPago) {
        alert('⚠️ Por favor selecciona un método de pago');
        return;
    }

    console.log('💳 Método de pago seleccionado:', metodoPago);

    // Validar campos específicos del método de pago
    if (!validarCamposPago(metodoPago)) {
        return;
    }

    // Verificar que el ID del pedido esté presente
    if (!idPedidoActual) {
        alert('❌ Error: No se encontró el ID del pedido');
        return;
    }

    // Botón de submit
    const btnSubmit = form.querySelector('button[type="submit"]');
    const textoOriginal = btnSubmit.innerHTML;
    btnSubmit.innerHTML = '<i class="bx bx-loader-alt bx-spin"></i> Procesando Pago...';
    btnSubmit.disabled = true;

    try {
        console.log('🔵 Enviando datos del pago...');
        console.log('📦 Datos del formulario:', Object.fromEntries(formData));

        const response = await fetch('/usuario/factura/procesar', {
            method: 'POST',
            body: formData
        });

        if (!response.ok) {
            const errorText = await response.text();
            throw new Error(errorText || 'Error al procesar el pago');
        }

        console.log('✅ Pago procesado exitosamente');

        // La redirección la maneja el controlador automáticamente
        // O podemos leer la respuesta si el backend envía JSON

    } catch (error) {
        console.error('❌ Error al procesar pago:', error);
        alert('Error al procesar el pago: ' + error.message);

        btnSubmit.innerHTML = textoOriginal;
        btnSubmit.disabled = false;
    }
}

// ========== FORMATEAR PRECIO ==========
function formatearPrecio(precio) {
    const precioNumerico = parseFloat(precio) || 0;
    return '$' + precioNumerico.toLocaleString('es-CO', {
        minimumFractionDigits: 0,
        maximumFractionDigits: 0
    });
}

// ========== VOLVER AL CARRITO ==========
function volverAlCarrito() {
    if (idPedidoActual) {
        window.location.href = `/usuario/carrito?idPedido=${idPedidoActual}`;
    } else {
        window.history.back();
    }
}

// ========== TOGGLE USER MENU ==========
function toggleUserMenu() {
    const dropdown = document.getElementById('userDropdown');
    if (dropdown) {
        dropdown.classList.toggle('show');
    }
}

// Cerrar dropdown al hacer clic fuera
window.addEventListener('click', function(e) {
    if (!e.target.closest('.user-profile-container')) {
        const dropdown = document.getElementById('userDropdown');
        if (dropdown && dropdown.classList.contains('show')) {
            dropdown.classList.remove('show');
        }
    }
});

// ========== ESTILOS ADICIONALES ==========
const style = document.createElement('style');
style.textContent = `
    .alerta-info {
        display: flex;
        gap: 1rem;
        padding: 1.25rem;
        background: #e3f2fd;
        border: 1px solid #90caf9;
        border-radius: 10px;
        margin-bottom: 1.5rem;
    }
    
    .alerta-info i {
        font-size: 1.5rem;
        color: #1976d2;
        flex-shrink: 0;
    }
    
    .alerta-info strong {
        display: block;
        color: #1976d2;
        margin-bottom: 0.5rem;
        font-size: 1rem;
    }
    
    .alerta-info p {
        color: #0d47a1;
        font-size: 0.9rem;
        margin: 0.25rem 0;
        line-height: 1.5;
    }
    
    .alerta-seguridad {
        display: flex;
        align-items: center;
        gap: 0.75rem;
        padding: 0.75rem 1rem;
        background: #f1f8e9;
        border: 1px solid #aed581;
        border-radius: 8px;
        margin-top: 1rem;
    }
    
    .alerta-seguridad i {
        font-size: 1.25rem;
        color: #558b2f;
    }
    
    .alerta-seguridad span {
        color: #33691e;
        font-size: 0.85rem;
    }
    
    .campo-form {
        margin-bottom: 1.25rem;
    }
    
    .campo-form label {
        display: flex;
        align-items: center;
        gap: 0.5rem;
        font-weight: 600;
        color: #333;
        margin-bottom: 0.5rem;
        font-size: 0.95rem;
    }
    
    .campo-form label i {
        color: #dc2626;
        font-size: 1.1rem;
    }
    
    .campo-form input {
        width: 100%;
        padding: 0.75rem 1rem;
        border: 2px solid #e0e0e0;
        border-radius: 8px;
        font-size: 0.95rem;
        transition: all 0.3s;
        font-family: 'Poppins', sans-serif;
    }
    
    .campo-form input:focus {
        outline: none;
        border-color: #dc2626;
        box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1);
    }
    
    .campo-form small {
        display: block;
        margin-top: 0.25rem;
        font-size: 0.8rem;
        color: #666;
    }
    
    .campos-inline {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 1rem;
    }
    
    .bx-spin {
        animation: spin 1s linear infinite;
    }
    
    @keyframes spin {
        from { transform: rotate(0deg); }
        to { transform: rotate(360deg); }
    }
    
    .item-info {
        display: flex;
        align-items: center;
        gap: 0.75rem;
    }
    
    .item-cantidad {
        background: #dc2626;
        color: white;
        padding: 0.25rem 0.625rem;
        border-radius: 6px;
        font-size: 0.8rem;
        font-weight: 600;
    }
    
    .item-nombre {
        font-size: 0.9rem;
        color: #333;
    }
    
    .item-precio {
        font-weight: 600;
        color: #dc2626;
    }
    
    @media (max-width: 768px) {
        .campos-inline {
            grid-template-columns: 1fr;
        }
    }
`;
document.head.appendChild(style);