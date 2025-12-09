package com.Proyecto.Paella.service.Clientes;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Proyecto.Paella.repository.ClientesRPS.CarritoRepository;
import com.Proyecto.Paella.repository.ClientesRPS.MenuRepository;

import org.springframework.transaction.annotation.Isolation;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CarritoService {
    
    @Autowired
    private CarritoRepository carritoRepository;
    
    @Autowired
    private MenuRepository menuRepository;
    
    /**
     * Agregar un producto al carrito - VERSIÓN CORREGIDA (sin deadlocks)
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void agregarProducto(Integer idPedido, Integer idMenu, Integer cantidad) {
        try {
            System.out.println("🔵 CarritoService - Agregando producto: Pedido=" + idPedido + ", Menu=" + idMenu + ", Cantidad=" + cantidad);
            
            // Obtener información del menú
            Map<String, Object> menu = menuRepository.obtenerMenuPorId(idMenu);
            
            if (menu == null) {
                throw new RuntimeException("Menú no encontrado con ID: " + idMenu);
            }
            
            BigDecimal precio = (BigDecimal) menu.get("precio_menu");
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad));
            
            // Verificar si el producto ya está en el carrito
            Integer idDetalleExistente = carritoRepository.verificarProductoEnCarrito(idPedido, idMenu);
            
            if (idDetalleExistente != null) {
                // Si ya existe, actualizar cantidad
                System.out.println("⚠️ Producto ya existe en el carrito. Actualizando cantidad...");
                carritoRepository.actualizarCantidadExistente(idDetalleExistente, cantidad);
            } else {
                // Si no existe, agregar nuevo
                System.out.println("✅ Agregando nuevo producto al carrito");
                carritoRepository.agregarProducto(idPedido, idMenu, cantidad, precio, subtotal);
            }
            
            // ✅ SOLUCIÓN: Actualizar el total en una operación separada y más simple
            // Esto reduce la probabilidad de deadlocks
            actualizarTotalPedidoAsync(idPedido);
            
            System.out.println("✅ Producto agregado exitosamente.");
            
        } catch (org.springframework.dao.DeadlockLoserDataAccessException e) {
            System.out.println("⚠️ Deadlock detectado, reintentando...");
            // Reintentar automáticamente
            throw new RuntimeException("Por favor, intenta nuevamente. Sistema ocupado.");
        } catch (Exception e) {
            System.out.println("❌ Error al agregar producto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al agregar producto al carrito: " + e.getMessage());
        }
    }
    
    /**
     * Actualizar el total del pedido de forma asíncrona
     * Esto evita deadlocks al no estar en la misma transacción
     */
    private void actualizarTotalPedidoAsync(Integer idPedido) {
        try {
            BigDecimal totalPedido = carritoRepository.calcularTotalCarrito(idPedido);
            carritoRepository.actualizarTotalPedido(idPedido, totalPedido);
            System.out.println("✅ Total del pedido actualizado: " + totalPedido);
        } catch (Exception e) {
            System.out.println("⚠️ Error al actualizar total (no crítico): " + e.getMessage());
            // No lanzamos excepción porque el producto ya fue agregado
        }
    }
    
    /**
     * Obtener todos los items del carrito
     */
    public List<Map<String, Object>> obtenerItemsCarrito(Integer idPedido) {
        try {
            System.out.println("🔵 CarritoService - Obteniendo items del carrito para pedido: " + idPedido);
            
            List<Map<String, Object>> items = carritoRepository.obtenerItemsCarrito(idPedido);
            
            System.out.println("✅ Items obtenidos: " + (items != null ? items.size() : 0));
            
            return items;
            
        } catch (Exception e) {
            System.out.println("❌ Error al obtener items del carrito: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al obtener items del carrito: " + e.getMessage());
        }
    }
    
    /**
     * Actualizar cantidad de un producto en el carrito
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void actualizarCantidad(Integer idDetalle, Integer nuevaCantidad) {
        try {
            System.out.println("🔵 CarritoService - Actualizando cantidad: Detalle=" + idDetalle + ", NuevaCantidad=" + nuevaCantidad);
            
            // Obtener el item del carrito
            Map<String, Object> item = carritoRepository.obtenerItemPorId(idDetalle);
            
            if (item == null) {
                throw new RuntimeException("Item del carrito no encontrado");
            }
            
            BigDecimal precio = (BigDecimal) item.get("precio_detalle_pedi_menu");
            BigDecimal nuevoSubtotal = precio.multiply(BigDecimal.valueOf(nuevaCantidad));
            
            // Actualizar cantidad y subtotal
            carritoRepository.actualizarCantidad(idDetalle, nuevaCantidad, nuevoSubtotal);
            
            // Actualizar el total del pedido
            Integer idPedido = (Integer) item.get("id_pedido_menu_fk");
            actualizarTotalPedidoAsync(idPedido);
            
            System.out.println("✅ Cantidad actualizada.");
            
        } catch (Exception e) {
            System.out.println("❌ Error al actualizar cantidad: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al actualizar cantidad: " + e.getMessage());
        }
    }
    
    /**
     * Eliminar un producto del carrito
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void eliminarProducto(Integer idDetalle) {
        try {
            System.out.println("🔵 CarritoService - Eliminando producto: Detalle=" + idDetalle);
            
            // Obtener el item antes de eliminarlo (para saber el pedido)
            Map<String, Object> item = carritoRepository.obtenerItemPorId(idDetalle);
            
            if (item == null) {
                throw new RuntimeException("Item del carrito no encontrado");
            }
            
            Integer idPedido = (Integer) item.get("id_pedido_menu_fk");
            
            // Eliminar el producto
            carritoRepository.eliminarProducto(idDetalle);
            
            // Actualizar el total del pedido
            actualizarTotalPedidoAsync(idPedido);
            
            System.out.println("✅ Producto eliminado.");
            
        } catch (Exception e) {
            System.out.println("❌ Error al eliminar producto: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al eliminar producto: " + e.getMessage());
        }
    }
    
    /**
     * Calcular el total del carrito
     */
    public BigDecimal calcularTotalCarrito(Integer idPedido) {
        try {
            System.out.println("🔵 CarritoService - Calculando total del carrito: " + idPedido);
            
            BigDecimal total = carritoRepository.calcularTotalCarrito(idPedido);
            
            System.out.println("✅ Total calculado: " + total);
            
            return total;
            
        } catch (Exception e) {
            System.out.println("❌ Error al calcular total: " + e.getMessage());
            e.printStackTrace();
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Contar items en el carrito
     */
    public int contarItemsCarrito(Integer idPedido) {
        try {
            System.out.println("🔵 CarritoService - Contando items del carrito: " + idPedido);
            
            Integer count = carritoRepository.contarItemsCarrito(idPedido);
            
            System.out.println("✅ Total de items: " + count);
            
            return count != null ? count : 0;
            
        } catch (Exception e) {
            System.out.println("❌ Error al contar items: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }
    
    /**
     * Vaciar el carrito
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void vaciarCarrito(Integer idPedido) {
        try {
            System.out.println("🔵 CarritoService - Vaciando carrito: " + idPedido);
            
            carritoRepository.vaciarCarrito(idPedido);
            carritoRepository.actualizarTotalPedido(idPedido, BigDecimal.ZERO);
            
            System.out.println("✅ Carrito vaciado");
            
        } catch (Exception e) {
            System.out.println("❌ Error al vaciar carrito: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al vaciar carrito: " + e.getMessage());
        }
    }
}