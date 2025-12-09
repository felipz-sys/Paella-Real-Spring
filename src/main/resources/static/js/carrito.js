/* 
=========================================
JavaScript - Carrito con Base de Datos
La Paella Real - VERSIÓN CORREGIDA
=========================================
*/

// Variable global para almacenar el ID del pedido actual
let idPedidoActual = null;

// Inicializar carrito al cargar la página
document.addEventListener('DOMContentLoaded', function() {
    // Primero intentar obtener del input oculto
    const inputPedido = document.getElementById('idPedidoActual');

    if (inputPedido && inputPedido.value) {
        idPedidoActual = inputPedido.value;
        console.log('✅ ID Pedido cargado desde input:', idPedidoActual);
    } else {
        // Si no existe el input, obtener de la URL
        const urlParams = new URLSearchParams(window.location.search);
        idPedidoActual = urlParams.get('idPedido');
        console.log('✅ ID Pedido cargado desde URL:', idPedidoActual);
    }

    if (idPedidoActual) {
        cargarCarritoDesdeBaseDatos();
    } else {
        console.error('❌ No se encontró el ID del pedido');
        mostrarNotificacion('Error: No se encontró el pedido', 'error');
    }

    // Event listeners para botones de agregar al carrito
    const botonesAgregar = document.querySelectorAll('.btn-add-cart');
    console.log(`📦 Se encontraron ${botonesAgregar.length} botones de agregar`);

    botonesAgregar.forEach(boton => {
        boton.addEventListener('click', function(e) {
            e.preventDefault();
            e.stopPropagation();

            const idMenu = this.getAttribute('data-id');
            const nombre = this.getAttribute('data-nombre');
            const precio = this.getAttribute('data-precio');
            const imagen = this.getAttribute('data-imagen');

            console.log('🛒 Botón clickeado:', { idMenu, nombre, precio, imagen });
            agregarAlCarrito(idMenu, nombre, precio, imagen);
        });
    });
});

// ========== FUNCIONES DEL CARRITO ==========

function toggleCarrito() {
    const panel = document.getElementById('carritoPanel');
    const overlay = document.getElementById('carritoOverlay');

    if (!panel || !overlay) {
        console.error('❌ No se encontraron los elementos del carrito');
        return;
    }

    panel.classList.toggle('active');
    overlay.classList.toggle('active');

    // Bloquear scroll del body cuando el carrito está abierto
    if (panel.classList.contains('active')) {
        document.body.style.overflow = 'hidden';
    } else {
        document.body.style.overflow = '';
    }
}

// Agregar producto al carrito (con AJAX a la BD)
async function agregarAlCarrito(idMenu, nombreMenu, precioMenu, imgMenu) {
    if (!idPedidoActual) {
        mostrarNotificacion('Primero debes crear un pedido', 'error');
        setTimeout(() => {
            window.location.href = '/usuario/hacer-pedido';
        }, 1500);
        return;
    }

    console.log('🛒 Agregando producto:', { idMenu, nombreMenu, precioMenu, idPedidoActual });

    try {
        // Crear FormData en lugar de query string
        const formData = new URLSearchParams();
        formData.append('idPedido', idPedidoActual);
        formData.append('idMenu', idMenu);
        formData.append('cantidad', '1');

        console.log('📤 Datos enviados:', {
            idPedido: idPedidoActual,
            idMenu: idMenu,
            cantidad: 1
        });

        const response = await fetch('/usuario/carrito/agregar', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData.toString()
        });

        console.log('📥 Respuesta HTTP status:', response.status);

        // Intentar leer la respuesta como texto primero para debug
        const responseText = await response.text();
        console.log('📥 Respuesta raw:', responseText);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status} - ${responseText}`);
        }

        // Intentar parsear como JSON
        let data;
        try {
            data = JSON.parse(responseText);
        } catch (e) {
            console.error('❌ Error parseando JSON:', e);
            throw new Error('Respuesta del servidor no es JSON válido');
        }

        console.log('✅ Respuesta del servidor:', data);

        if (data.success) {
            mostrarNotificacion('Producto agregado al carrito', 'success');

            // Recargar items del carrito
            await cargarCarritoDesdeBaseDatos();

            // Abrir carrito automáticamente
            const panel = document.getElementById('carritoPanel');
            if (panel && !panel.classList.contains('active')) {
                toggleCarrito();
            }
        } else {
            mostrarNotificacion(data.message || 'Error al agregar producto', 'error');
        }

    } catch (error) {
        console.error('❌ Error al agregar producto:', error);
        mostrarNotificacion('Error al agregar el producto: ' + error.message, 'error');
    }
}

// Cargar items del carrito desde la base de datos
async function cargarCarritoDesdeBaseDatos() {
    if (!idPedidoActual) {
        console.error('❌ No hay ID de pedido para cargar');
        return;
    }

    try {
        console.log('📥 Cargando carrito para pedido:', idPedidoActual);

        const response = await fetch(`/usuario/carrito/items?idPedido=${idPedidoActual}`);

        console.log('📥 Respuesta status:', response.status);

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const items = await response.json();
        console.log('✅ Items del carrito cargados:', items);

        renderizarCarrito(items);

        // Calcular y mostrar total
        const total = items.reduce((sum, item) =>
            sum + parseFloat(item.subtotal_detalle_pedi_menu || 0), 0);

        const totalPrecioElement = document.getElementById('totalPrecio');
        if (totalPrecioElement) {
            totalPrecioElement.textContent = formatearPrecio(total);
        }

        // Actualizar badge del carrito si existe
        actualizarBadgeCarrito(items.length);

    } catch (error) {
        console.error('❌ Error al cargar carrito:', error);
        mostrarNotificacion('Error al cargar el carrito', 'error');
    }
}

// Actualizar badge del contador del carrito
function actualizarBadgeCarrito(cantidad) {
    const badge = document.querySelector('.carrito-badge');
    if (badge) {
        badge.textContent = cantidad;
        badge.style.display = cantidad > 0 ? 'flex' : 'none';
    }
}

// Renderizar items del carrito
function renderizarCarrito(items) {
    const contenido = document.getElementById('carritoContenido');
    const vacio = document.getElementById('carritoVacio');
    const footer = document.getElementById('carritoFooter');

    if (!contenido || !vacio || !footer) {
        console.error('❌ No se encontraron los elementos del carrito');
        return;
    }

    // Limpiar contenido
    contenido.innerHTML = '';

    if (!items || items.length === 0) {
        vacio.style.display = 'flex';
        footer.style.display = 'none';
        contenido.style.display = 'none';
        console.log('ℹ️ Carrito vacío');
    } else {
        vacio.style.display = 'none';
        footer.style.display = 'block';
        contenido.style.display = 'block';
        console.log(`✅ Renderizando ${items.length} productos`);

        items.forEach(item => {
            const itemHTML = `
                <div class="carrito-item">
                    <img src="${item.img_menu}" 
                         alt="${item.nom_menu}" 
                         class="carrito-item-img"
                         onerror="this.src='https://via.placeholder.com/100x100/FF6B6B/FFFFFF?text=Producto'">
                    <div class="carrito-item-info">
                        <div class="carrito-item-nombre">${item.nom_menu}</div>
                        <div class="carrito-item-precio">${formatearPrecio(item.precio_detalle_pedi_menu)}</div>
                        <div class="carrito-item-controles">
                            <button class="btn-cantidad" onclick="cambiarCantidad(${item.id_detalle_pedido_menu_pk}, ${item.cant_detalle_pedi_menu - 1})">
                                <i class='bx bx-minus'></i>
                            </button>
                            <span class="cantidad-display">${item.cant_detalle_pedi_menu}</span>
                            <button class="btn-cantidad" onclick="cambiarCantidad(${item.id_detalle_pedido_menu_pk}, ${item.cant_detalle_pedi_menu + 1})">
                                <i class='bx bx-plus'></i>
                            </button>
                            <button class="btn-eliminar" onclick="eliminarDelCarrito(${item.id_detalle_pedido_menu_pk})">
                                <i class='bx bx-trash'></i>
                            </button>
                        </div>
                        <div class="carrito-item-subtotal">
                            Subtotal: ${formatearPrecio(item.subtotal_detalle_pedi_menu)}
                        </div>
                    </div>
                </div>
            `;
            contenido.innerHTML += itemHTML;
        });
    }
}

// Cambiar cantidad de un producto
async function cambiarCantidad(idDetalle, nuevaCantidad) {
    if (nuevaCantidad < 1) {
        eliminarDelCarrito(idDetalle);
        return;
    }

    console.log(`🔄 Actualizando cantidad - Detalle: ${idDetalle}, Nueva cantidad: ${nuevaCantidad}`);

    try {
        const formData = new URLSearchParams();
        formData.append('idDetalle', idDetalle);
        formData.append('cantidad', nuevaCantidad);

        const response = await fetch('/usuario/carrito/actualizar', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData.toString()
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();

        if (data.success) {
            console.log('✅ Cantidad actualizada');
            await cargarCarritoDesdeBaseDatos();
        } else {
            mostrarNotificacion(data.message || 'Error al actualizar cantidad', 'error');
        }

    } catch (error) {
        console.error('❌ Error al actualizar cantidad:', error);
        mostrarNotificacion('Error al actualizar la cantidad', 'error');
    }
}

// Eliminar producto del carrito
async function eliminarDelCarrito(idDetalle) {
    if (!confirm('¿Deseas eliminar este producto del carrito?')) {
        return;
    }

    console.log(`🗑️ Eliminando producto - Detalle: ${idDetalle}`);

    try {
        const formData = new URLSearchParams();
        formData.append('idDetalle', idDetalle);

        const response = await fetch('/usuario/carrito/eliminar', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData.toString()
        });

        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }

        const data = await response.json();

        if (data.success) {
            console.log('✅ Producto eliminado');
            mostrarNotificacion('Producto eliminado del carrito', 'info');
            await cargarCarritoDesdeBaseDatos();
        } else {
            mostrarNotificacion(data.message || 'Error al eliminar producto', 'error');
        }

    } catch (error) {
        console.error('❌ Error al eliminar producto:', error);
        mostrarNotificacion('Error al eliminar el producto', 'error');
    }
}

// Formatear precio
function formatearPrecio(precio) {
    const precioNumerico = parseFloat(precio) || 0;
    return '$' + precioNumerico.toLocaleString('es-CO', {
        minimumFractionDigits: 0,
        maximumFractionDigits: 0
    });
}

// ========== PROCESAR PEDIDO ==========

function procesarPedido() {
    // Obtener total de items desde el contenido del carrito
    const items = document.querySelectorAll('.carrito-item');
    const contador = items.length;

    console.log(`💳 Procesando pedido - Items en carrito: ${contador}`);

    if (contador === 0) {
        mostrarNotificacion('El carrito está vacío. Agrega productos antes de continuar.', 'warning');
        return;
    }

    if (!idPedidoActual) {
        mostrarNotificacion('Error: No se encontró el pedido', 'error');
        return;
    }

    mostrarNotificacion('Redirigiendo al pago...', 'info');

    setTimeout(() => {
        console.log(`➡️ Redirigiendo a: /usuario/factura/pago?idPedido=${idPedidoActual}`);
        window.location.href = `/usuario/factura/pago?idPedido=${idPedidoActual}`;
    }, 800);
}

// ========== NOTIFICACIONES ==========

function mostrarNotificacion(mensaje, tipo) {
    // Remover notificaciones anteriores
    const notificacionesAnteriores = document.querySelectorAll('.notificacion');
    notificacionesAnteriores.forEach(n => n.remove());

    const notificacion = document.createElement('div');
    notificacion.className = `notificacion notificacion-${tipo}`;
    notificacion.innerHTML = `
        <i class='bx ${obtenerIconoNotificacion(tipo)}'></i>
        <span>${mensaje}</span>
    `;

    notificacion.style.cssText = `
        position: fixed;
        top: 100px;
        right: 30px;
        background: ${obtenerColorNotificacion(tipo)};
        color: white;
        padding: 1rem 1.5rem;
        border-radius: 10px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        display: flex;
        align-items: center;
        gap: 0.75rem;
        z-index: 10000;
        animation: slideInRight 0.3s ease;
        font-weight: 500;
        max-width: 350px;
    `;

    document.body.appendChild(notificacion);

    setTimeout(() => {
        notificacion.style.animation = 'slideOutRight 0.3s ease';
        setTimeout(() => {
            if (notificacion.parentNode) {
                document.body.removeChild(notificacion);
            }
        }, 300);
    }, 3000);
}

function obtenerIconoNotificacion(tipo) {
    const iconos = {
        'success': 'bx-check-circle',
        'error': 'bx-error-circle',
        'info': 'bx-info-circle',
        'warning': 'bx-error'
    };
    return iconos[tipo] || 'bx-info-circle';
}

function obtenerColorNotificacion(tipo) {
    const colores = {
        'success': '#00b894',
        'error': '#e74c3c',
        'info': '#3498db',
        'warning': '#f39c12'
    };
    return colores[tipo] || '#3498db';
}

// ========== FILTROS DE MENÚ ==========

function toggleUserMenu() {
    const dropdown = document.getElementById('userDropdown');
    if (dropdown) {
        dropdown.classList.toggle('show');
    }
}

// Cerrar menú de usuario al hacer clic fuera
document.addEventListener('click', function(event) {
    if (!event.target.closest('.user-profile-container')) {
        const dropdown = document.getElementById('userDropdown');
        if (dropdown && dropdown.classList.contains('show')) {
            dropdown.classList.remove('show');
        }
    }
});

function filtrarMenu(categoria) {
    // Remover clase active de todos los botones
    document.querySelectorAll('.filtro-btn').forEach(btn => btn.classList.remove('active'));

    // Agregar clase active al botón clickeado
    event.target.classList.add('active');

    const categorias = document.querySelectorAll('.categoria-menu');

    categorias.forEach(cat => {
        if (categoria === 'todos') {
            cat.style.display = 'block';
            cat.style.animation = 'fadeInUp 0.3s ease forwards';
        } else {
            if (cat.dataset.categoria === categoria) {
                cat.style.display = 'block';
                cat.style.animation = 'fadeInUp 0.3s ease forwards';
            } else {
                cat.style.display = 'none';
            }
        }
    });
}

// ========== ANIMACIONES CSS ==========

const style = document.createElement('style');
style.textContent = `
    @keyframes slideInRight {
        from {
            transform: translateX(400px);
            opacity: 0;
        }
        to {
            transform: translateX(0);
            opacity: 1;
        }
    }
    
    @keyframes slideOutRight {
        from {
            transform: translateX(0);
            opacity: 1;
        }
        to {
            transform: translateX(400px);
            opacity: 0;
        }
    }
    
    @keyframes fadeInUp {
        from {
            opacity: 0;
            transform: translateY(20px);
        }
        to {
            opacity: 1;
            transform: translateY(0);
        }
    }
    
    .notificacion i {
        font-size: 1.3rem;
    }
    
    .carrito-item-subtotal {
        margin-top: 8px;
        font-size: 0.9rem;
        color: #2ecc71;
        font-weight: 600;
    }
`;
document.head.appendChild(style);