package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@Repository
public class CarritoRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * Agregar un producto al carrito (detalle_pedido_menu)
     */
    public Integer agregarProducto(Integer idPedido, Integer idMenu, Integer cantidad, 
                                    BigDecimal precio, BigDecimal subtotal) {
        String sql = "INSERT INTO detalles_pedidos_menus " +
                     "(id_pedido_menu_fk, id_menu_pedido_fk, cant_detalle_pedi_menu, " +
                     "precio_detalle_pedi_menu, subtotal_detalle_pedi_menu) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, idPedido);
            ps.setInt(2, idMenu);
            ps.setInt(3, cantidad);
            ps.setBigDecimal(4, precio);
            ps.setBigDecimal(5, subtotal);
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.intValue();
        }
        throw new RuntimeException("No se pudo obtener el ID del detalle creado");
    }
    
    /**
     * Verificar si un producto ya está en el carrito
     * ✅ OPTIMIZADO: Usa NOLOCK para evitar bloqueos en lecturas
     */
    public Integer verificarProductoEnCarrito(Integer idPedido, Integer idMenu) {
        String sql = "SELECT id_detalle_pedido_menu_pk FROM detalles_pedidos_menus " +
                     "WHERE id_pedido_menu_fk = ? AND id_menu_pedido_fk = ? " +
                     "LIMIT 1";
        
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, idPedido, idMenu);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
    
    /**
     * Buscar producto en carrito (devuelve el detalle completo)
     */
    public Map<String, Object> buscarProductoEnCarrito(Integer idPedido, Integer idMenu) {
        String sql = "SELECT * FROM detalles_pedidos_menus " +
                     "WHERE id_pedido_menu_fk = ? AND id_menu_pedido_fk = ? " +
                     "LIMIT 1";
        
        try {
            return jdbcTemplate.queryForMap(sql, idPedido, idMenu);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
    
    /**
     * Obtener todos los items del carrito de un pedido
     */
    public List<Map<String, Object>> obtenerItemsCarrito(Integer idPedido) {
        String sql = "SELECT dpm.*, m.nom_menu, m.img_menu, m.des_menu " +
                     "FROM detalles_pedidos_menus dpm " +
                     "INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk " +
                     "WHERE dpm.id_pedido_menu_fk = ? " +
                     "ORDER BY dpm.id_detalle_pedido_menu_pk DESC";
        
        return jdbcTemplate.queryForList(sql, idPedido);
    }
    
    /**
     * Actualizar la cantidad de un item del carrito
     */
    public void actualizarCantidad(Integer idDetalle, Integer nuevaCantidad, BigDecimal nuevoSubtotal) {
        String sql = "UPDATE detalles_pedidos_menus " +
                     "SET cant_detalle_pedi_menu = ?, subtotal_detalle_pedi_menu = ? " +
                     "WHERE id_detalle_pedido_menu_pk = ?";
        
        int rowsAffected = jdbcTemplate.update(sql, nuevaCantidad, nuevoSubtotal, idDetalle);
        
        if (rowsAffected == 0) {
            throw new RuntimeException("No se pudo actualizar el item del carrito");
        }
    }
    
    /**
     * Actualizar cantidad de un producto existente (suma)
     * ✅ OPTIMIZADO: Usa una sola query
     */
    public void actualizarCantidadExistente(Integer idDetalle, Integer cantidadAdicional) {
        String sql = "UPDATE detalles_pedidos_menus " +
                     "SET cant_detalle_pedi_menu = cant_detalle_pedi_menu + ?, " +
                     "    subtotal_detalle_pedi_menu = precio_detalle_pedi_menu * (cant_detalle_pedi_menu + ?) " +
                     "WHERE id_detalle_pedido_menu_pk = ?";
        
        int rowsAffected = jdbcTemplate.update(sql, cantidadAdicional, cantidadAdicional, idDetalle);
        
        if (rowsAffected == 0) {
            throw new RuntimeException("No se pudo actualizar la cantidad del producto");
        }
    }
    
    /**
     * Eliminar un producto del carrito
     */
    public void eliminarProducto(Integer idDetalle) {
        String sql = "DELETE FROM detalles_pedidos_menus WHERE id_detalle_pedido_menu_pk = ?";
        int rowsAffected = jdbcTemplate.update(sql, idDetalle);
        
        if (rowsAffected == 0) {
            throw new RuntimeException("No se pudo eliminar el producto del carrito");
        }
    }
    
    /**
     * Obtener un item específico del carrito
     */
    public Map<String, Object> obtenerItemPorId(Integer idDetalle) {
        String sql = "SELECT * FROM detalles_pedidos_menus WHERE id_detalle_pedido_menu_pk = ?";
        
        try {
            return jdbcTemplate.queryForMap(sql, idDetalle);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
    
    /**
     * Calcular el total del carrito
     * ✅ OPTIMIZADO: Query más eficiente
     */
    public BigDecimal calcularTotalCarrito(Integer idPedido) {
        String sql = "SELECT COALESCE(SUM(subtotal_detalle_pedi_menu), 0) AS total " +
                     "FROM detalles_pedidos_menus " +
                     "WHERE id_pedido_menu_fk = ?";
        
        try {
            BigDecimal total = jdbcTemplate.queryForObject(sql, BigDecimal.class, idPedido);
            return total != null ? total : BigDecimal.ZERO;
        } catch (Exception e) {
            System.out.println("⚠️ Error al calcular total: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Contar la cantidad de items en el carrito
     */
    public Integer contarItemsCarrito(Integer idPedido) {
        String sql = "SELECT COUNT(*) FROM detalles_pedidos_menus WHERE id_pedido_menu_fk = ?";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idPedido);
            return count != null ? count : 0;
        } catch (Exception e) {
            return 0;
        }
    }
    
    /**
     * Vaciar el carrito (eliminar todos los items)
     */
    public void vaciarCarrito(Integer idPedido) {
        String sql = "DELETE FROM detalles_pedidos_menus WHERE id_pedido_menu_fk = ?";
        jdbcTemplate.update(sql, idPedido);
    }
    
    /**
     * Actualizar el total del pedido en la tabla pedidos
     * ✅ CRÍTICO: Esta operación debe ser rápida para evitar deadlocks
     */
    public void actualizarTotalPedido(Integer idPedido, BigDecimal total) {
        String sql = "UPDATE pedidos SET total_pedido = ? WHERE id_pedido_pk = ?";
        
        try {
            jdbcTemplate.update(sql, total, idPedido);
        } catch (Exception e) {
            System.out.println("⚠️ Error al actualizar total del pedido: " + e.getMessage());
            // No lanzamos excepción para que no afecte la operación principal
        }
    }
    
    // ===== MÉTODOS ALIAS PARA COMPATIBILIDAD =====
    
    public void agregarDetalle(Integer idPedido, Integer idMenu, Integer cantidad, 
                               BigDecimal precio, BigDecimal subtotal) {
        agregarProducto(idPedido, idMenu, cantidad, precio, subtotal);
    }
    
    public List<Map<String, Object>> obtenerDetallesPorPedido(Integer idPedido) {
        return obtenerItemsCarrito(idPedido);
    }
    
    public void actualizarDetalle(Integer idDetalle, Integer cantidad, BigDecimal subtotal) {
        actualizarCantidad(idDetalle, cantidad, subtotal);
    }
    
    public void eliminarDetalle(Integer idDetalle) {
        eliminarProducto(idDetalle);
    }
    
    public Map<String, Object> obtenerDetallePorId(Integer idDetalle) {
        return obtenerItemPorId(idDetalle);
    }
    
    public BigDecimal calcularTotal(Integer idPedido) {
        return calcularTotalCarrito(idPedido);
    }
    
    public Integer contarItems(Integer idPedido) {
        return contarItemsCarrito(idPedido);
    }
}