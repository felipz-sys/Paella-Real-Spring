package com.Proyecto.Paella.repository.ClientesRPS;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@Repository
public class FacturaRepository {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    /**
     * Insertar una nueva factura
     */
    public Integer insertarFactura(LocalDate fecha, LocalTime hora, BigDecimal total, 
                                    Integer idCliente, Integer idPedido) {
        String sql = "INSERT INTO facturas (fecha_factu, hora_factu, total_factu, id_clien_factu_fk, id_pedido_factu_fk) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setDate(1, java.sql.Date.valueOf(fecha));
            ps.setTime(2, java.sql.Time.valueOf(hora));
            ps.setBigDecimal(3, total);
            ps.setInt(4, idCliente);
            ps.setInt(5, idPedido);
            return ps;
        }, keyHolder);
        
        Number key = keyHolder.getKey();
        if (key != null) {
            return key.intValue();
        }
        throw new RuntimeException("No se pudo obtener el ID de la factura creada");
    }
    
    /**
     * Obtener factura por ID con detalles completos
     */
    public Map<String, Object> obtenerFacturaPorId(Integer idFactura) {
        String sql = "SELECT f.*, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) AS nombre_cliente, " +
                     "c.correo_clien, " +
                     "p.estado_pedido, " +
                     "p.tipo_pedido, " +
                     "mp.tipo_met_pago, " +
                     "pg.estado_pago, " +
                     "pg.monto_pago " +
                     "FROM facturas f " +
                     "INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk " +
                     "INNER JOIN pedidos p ON f.id_pedido_factu_fk = p.id_pedido_pk " +
                     "LEFT JOIN pagos pg ON pg.id_factu_pago_fk = f.id_factu_pk " +
                     "LEFT JOIN metodos_pagos mp ON pg.id_met_pago_fk = mp.id_met_pago_pk " +
                     "WHERE f.id_factu_pk = ?";
        
        return jdbcTemplate.queryForMap(sql, idFactura);
    }
    
    /**
     * Obtener todas las facturas de un cliente
     */
    public List<Map<String, Object>> obtenerFacturasPorCliente(Integer idCliente) {
        String sql = "SELECT f.*, " +
                     "p.estado_pedido, " +
                     "p.tipo_pedido, " +
                     "pg.estado_pago " +
                     "FROM facturas f " +
                     "INNER JOIN pedidos p ON f.id_pedido_factu_fk = p.id_pedido_pk " +
                     "LEFT JOIN pagos pg ON pg.id_factu_pago_fk = f.id_factu_pk " +
                     "WHERE f.id_clien_factu_fk = ? " +
                     "ORDER BY f.fecha_factu DESC, f.hora_factu DESC";
        
        return jdbcTemplate.queryForList(sql, idCliente);
    }
    
    /**
     * Obtener detalles de productos de una factura
     */
    public List<Map<String, Object>> obtenerDetallesFactura(Integer idPedido) {
        String sql = "SELECT dpm.*, " +
                     "m.nom_menu, " +
                     "m.precio_menu " +
                     "FROM detalles_pedidos_menus dpm " +
                     "INNER JOIN menus m ON dpm.id_menu_pedido_fk = m.id_menu_pk " +
                     "WHERE dpm.id_pedido_menu_fk = ?";
        
        return jdbcTemplate.queryForList(sql, idPedido);
    }
    
    /**
     * Obtener resumen de ventas por rango de fechas - REQUERIDO POR FACTURASERVICE
     */
    public List<Map<String, Object>> obtenerResumenVentas(LocalDate fechaInicio, LocalDate fechaFin) {
        String sql = "SELECT DATE(f.fecha_factu) as fecha, " +
                     "COUNT(f.id_factu_pk) as total_facturas, " +
                     "SUM(f.total_factu) as total_ventas, " +
                     "AVG(f.total_factu) as promedio_venta " +
                     "FROM facturas f " +
                     "WHERE f.fecha_factu BETWEEN ? AND ? " +
                     "GROUP BY DATE(f.fecha_factu) " +
                     "ORDER BY fecha DESC";
        
        return jdbcTemplate.queryForList(sql, 
            java.sql.Date.valueOf(fechaInicio), 
            java.sql.Date.valueOf(fechaFin));
    }
    
    /**
     * Obtener todas las facturas (para admin)
     */
    public List<Map<String, Object>> listarTodasFacturas() {
        String sql = "SELECT f.*, " +
                     "CONCAT(c.nom_clien, ' ', c.apellido_clien) AS nombre_cliente, " +
                     "p.estado_pedido, " +
                     "pg.estado_pago " +
                     "FROM facturas f " +
                     "INNER JOIN clientes c ON f.id_clien_factu_fk = c.id_clien_pk " +
                     "INNER JOIN pedidos p ON f.id_pedido_factu_fk = p.id_pedido_pk " +
                     "LEFT JOIN pagos pg ON pg.id_factu_pago_fk = f.id_factu_pk " +
                     "ORDER BY f.fecha_factu DESC, f.hora_factu DESC";
        
        return jdbcTemplate.queryForList(sql);
    }
    
    /**
     * Actualizar total de factura
     */
    public void actualizarTotalFactura(Integer idFactura, BigDecimal nuevoTotal) {
        String sql = "UPDATE facturas SET total_factu = ? WHERE id_factu_pk = ?";
        jdbcTemplate.update(sql, nuevoTotal, idFactura);
    }
    
    /**
     * Verificar si existe una factura para un pedido
     */
    public boolean existeFacturaParaPedido(Integer idPedido) {
        String sql = "SELECT COUNT(*) FROM facturas WHERE id_pedido_factu_fk = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, idPedido);
        return count != null && count > 0;
    }
    
    /**
     * Obtener factura por ID de pedido
     */
    public Map<String, Object> obtenerFacturaPorPedido(Integer idPedido) {
        String sql = "SELECT * FROM facturas WHERE id_pedido_factu_fk = ?";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, idPedido);
        return results.isEmpty() ? null : results.get(0);
    }
}